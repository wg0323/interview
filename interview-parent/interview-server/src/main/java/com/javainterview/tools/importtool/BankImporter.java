package com.javainterview.tools.importtool;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 题库导入编排：解析 Markdown、处理图片、按 source_question_id 幂等落库。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BankImporter {

    private static final Pattern IMAGE_PATTERN =
            Pattern.compile("!\\[([^\\]]*)\\]\\((images/[^)]+)\\)");
    private static final String COPYRIGHT_NOTE = "外部抓取整理，仅非商业公益展示";

    private final MarkdownBankParser parser;
    private final ImageAssetService imageAssetService;
    private final ImportProperties properties;
    private final JdbcTemplate jdbcTemplate;
    private final TransactionTemplate transactionTemplate;
    private final ObjectMapper objectMapper;

    public ImportSummary run() {
        try {
            if (!properties.isDryRun()) {
                imageAssetService.prepareBucket();
            }
            List<Path> files = listBankFiles();
            Map<String, Long> categoryIds = categoryIds();
            int total = 0;
            int success = 0;
            int failed = 0;
            List<String> duplicates = new ArrayList<>();
            Map<String, String> seenSourceIds = new LinkedHashMap<>();

            for (Path file : files) {
                ParsedBank bank = parser.parse(file);
                log.info("解析题库 {}: {} 题", bank.getFileName(), bank.getQuestions().size());
                total += bank.getQuestions().size();
                if (properties.isDryRun()) {
                    continue;
                }
                Long categoryId = categoryIds.get(bank.getCategoryName());
                if (categoryId == null) {
                    log.error("分类不存在: {}", bank.getCategoryName());
                    failed += bank.getQuestions().size();
                    continue;
                }
                BankResult result = importBank(bank, categoryId, duplicates, seenSourceIds);
                success += result.success();
                failed += result.failed();
                writeImportLog(bank, result, duplicates, null);
            }

            if (!duplicates.isEmpty()) {
                log.info("重复题（同源 ID）{} 组，已全部入库，待后台合并: {}", duplicates.size(), duplicates);
            }
            log.info("导入结束: 解析 {} 题，成功 {}，失败 {}", total, success, failed);
            return new ImportSummary(total, success, failed, duplicates.size());
        } catch (Exception exception) {
            throw new IllegalStateException("题库导入失败", exception);
        }
    }

    public BankResult importBank(ParsedBank bank, Long categoryId, List<String> duplicates,
                                  Map<String, String> seenSourceIds) {
        int success = 0;
        int failed = 0;
        for (ParsedQuestion question : bank.getQuestions()) {
            String firstBank = seenSourceIds.putIfAbsent(
                    question.getSourceQuestionId(), bank.getBankName());
            if (firstBank != null) {
                duplicates.add(firstBank + " ↔ " + bank.getBankName()
                        + " : " + question.getSourceQuestionId());
            }
            try {
                importQuestion(bank, categoryId, question);
                success++;
            } catch (Exception exception) {
                failed++;
                log.error("题目导入失败: {}", question.getTitle(), exception);
            }
        }
        return new BankResult(success, failed);
    }

    private void importQuestion(ParsedBank bank, Long categoryId, ParsedQuestion question) {
        Long existingId = findQuestionId(question.getSourceQuestionId());
        long questionId = existingId == null ? IdWorker.getId() : existingId;

        List<ImageAssetService.ImageInfo> images = new ArrayList<>();
        String answerMd = replaceImages(question.getAnswerMd(), questionId, images);
        String answerText = question.getAnswerText();

        transactionTemplate.executeWithoutResult(status -> {
            if (existingId == null) {
                insertQuestion(questionId, categoryId, bank, question);
            } else {
                updateQuestion(questionId, categoryId, bank, question);
            }
            upsertAnswer(questionId, answerMd, answerText);
            replaceTags(questionId, question.getTags());
            replaceImages(questionId, images);
            replaceOutbox(questionId, categoryId, question, answerText);
        });
    }

    private Long findQuestionId(String sourceQuestionId) {
        // 不过滤 is_deleted：uk_source_question_id 被已删除行占用，重复导入必须走更新复活而不是插入
        List<Long> ids = jdbcTemplate.queryForList(
                "SELECT id FROM question WHERE source_question_id = ?",
                Long.class, sourceQuestionId);
        return ids.isEmpty() ? null : ids.get(0);
    }

    private void insertQuestion(long id, long categoryId, ParsedBank bank, ParsedQuestion question) {
        jdbcTemplate.update("""
                INSERT INTO question (id, category_id, title, difficulty, type, source_platform,
                    source_bank_id, source_bank_name, source_question_id, source_url, source_fetched_at,
                    answer_source_type, copyright_note, status, is_deleted, create_time, update_time)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1, 0, NOW(), NOW())
                """,
                id, categoryId, question.getTitle(), question.getDifficulty(), question.getType(),
                "mianshiya", bank.getBankId(), bank.getBankName(), question.getSourceQuestionId(),
                question.getSourceUrl(), toTimestamp(bank.getFetchedAt()),
                question.getAnswerSourceType(), COPYRIGHT_NOTE);
    }

    private void updateQuestion(long id, long categoryId, ParsedBank bank, ParsedQuestion question) {
        jdbcTemplate.update("""
                UPDATE question SET category_id = ?, title = ?, difficulty = ?, type = ?,
                    source_bank_id = ?, source_bank_name = ?, source_url = ?, source_fetched_at = ?,
                    answer_source_type = ?, status = 1, is_deleted = 0, update_time = NOW()
                WHERE id = ?
                """,
                categoryId, question.getTitle(), question.getDifficulty(), question.getType(),
                bank.getBankId(), bank.getBankName(), question.getSourceUrl(),
                toTimestamp(bank.getFetchedAt()), question.getAnswerSourceType(), id);
    }

    private void upsertAnswer(long questionId, String answerMd, String answerText) {
        jdbcTemplate.update("""
                INSERT INTO question_answer (id, question_id, answer_md, answer_text, is_deleted,
                    create_time, update_time)
                VALUES (?, ?, ?, ?, 0, NOW(), NOW())
                ON DUPLICATE KEY UPDATE answer_md = VALUES(answer_md),
                    answer_text = VALUES(answer_text), is_deleted = 0, update_time = NOW()
                """, IdWorker.getId(), questionId, answerMd, answerText);
    }

    private void replaceTags(long questionId, List<String> tags) {
        jdbcTemplate.update("DELETE FROM question_tag WHERE question_id = ?", questionId);
        for (String tag : tags) {
            jdbcTemplate.update("INSERT IGNORE INTO tag (id, name, is_deleted) VALUES (?, ?, 0)",
                    IdWorker.getId(), tag);
            Long tagId = jdbcTemplate.queryForObject("SELECT id FROM tag WHERE name = ?",
                    Long.class, tag);
            jdbcTemplate.update("""
                    INSERT INTO question_tag (id, question_id, tag_id, is_deleted, create_time, update_time)
                    VALUES (?, ?, ?, 0, NOW(), NOW())
                    """, IdWorker.getId(), questionId, tagId);
        }
    }

    private void replaceImages(long questionId, List<ImageAssetService.ImageInfo> images) {
        jdbcTemplate.update("DELETE FROM question_image WHERE question_id = ?", questionId);
        for (ImageAssetService.ImageInfo image : images) {
            jdbcTemplate.update("""
                    INSERT INTO question_image (id, question_id, object_key, source_url, format,
                        file_size, width, height, status, is_deleted, create_time, update_time)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, 1, 0, NOW(), NOW())
                    """, IdWorker.getId(), questionId, image.objectKey(), image.sourceUrl(),
                    image.format(), image.fileSize(), image.width(), image.height());
        }
    }

    private void replaceOutbox(long questionId, long categoryId, ParsedQuestion question,
                               String answerText) {
        jdbcTemplate.update(
                "DELETE FROM search_outbox WHERE aggregate_type = 1 AND aggregate_id = ?",
                questionId);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("id", String.valueOf(questionId));
        payload.put("categoryId", String.valueOf(categoryId));
        payload.put("title", question.getTitle());
        payload.put("difficulty", question.getDifficulty());
        payload.put("type", question.getType());
        payload.put("tags", question.getTags());
        payload.put("answerText", answerText);
        try {
            jdbcTemplate.update("""
                    INSERT INTO search_outbox (id, aggregate_type, aggregate_id, operation,
                        payload_json, status, retry_count, next_retry_time, create_time, update_time)
                    VALUES (?, 1, ?, 1, ?, 0, 0, NOW(), NOW(), NOW())
                    """, IdWorker.getId(), questionId,
                    objectMapper.writeValueAsString(payload));
        } catch (Exception exception) {
            throw new IllegalStateException("写入 search_outbox 失败", exception);
        }
    }

    private String replaceImages(String answerMd, long questionId,
                                 List<ImageAssetService.ImageInfo> images) {
        Matcher matcher = IMAGE_PATTERN.matcher(answerMd);
        StringBuffer buffer = new StringBuffer();
        List<String> importedKeys = new ArrayList<>();
        Path root = Path.of(properties.getRootDir());
        while (matcher.find()) {
            String relative = matcher.group(2);
            Path imagePath = root.resolve(relative);
            if (!Files.isRegularFile(imagePath)) {
                log.warn("图片不存在，保留原引用: {}", imagePath);
                matcher.appendReplacement(buffer, Matcher.quoteReplacement(matcher.group(0)));
                continue;
            }
            ImageAssetService.ImageInfo info =
                    imageAssetService.importImage(imagePath, questionId, relative);
            matcher.appendReplacement(buffer,
                    Matcher.quoteReplacement("![" + matcher.group(1) + "](" + info.url() + ")"));
            if (importedKeys.add(info.objectKey())) {
                images.add(info);
            }
        }
        matcher.appendTail(buffer);
        return buffer.toString();
    }

    public void writeImportLog(ParsedBank bank, BankResult result, List<String> duplicates,
                               Long adminId) {
        try {
            Map<String, Object> detail = new LinkedHashMap<>();
            detail.put("bank", bank.getBankName());
            detail.put("questions", bank.getQuestions().size());
            detail.put("success", result.success());
            detail.put("failed", result.failed());
            detail.put("duplicates", duplicates);
            jdbcTemplate.update("""
                    INSERT INTO import_log (id, admin_id, file_name, total, success, skipped, fail,
                        detail_json, create_time, update_time)
                    VALUES (?, ?, ?, ?, ?, 0, ?, ?, NOW(), NOW())
                    """, IdWorker.getId(), adminId, bank.getFileName(),
                    bank.getQuestions().size(), result.success(), result.failed(),
                    objectMapper.writeValueAsString(detail));
        } catch (Exception exception) {
            log.warn("写入导入日志失败: {}", bank.getFileName(), exception);
        }
    }

    private List<Path> listBankFiles() throws Exception {
        Path root = Path.of(properties.getRootDir());
        try (var stream = Files.list(root)) {
            return stream
                    .filter(path -> path.getFileName().toString().endsWith(".md"))
                    .filter(path -> properties.getBank().isEmpty()
                            || path.getFileName().toString().contains(properties.getBank()))
                    .sorted()
                    .toList();
        }
    }

    private Map<String, Long> categoryIds() {
        Map<String, Long> result = new LinkedHashMap<>();
        jdbcTemplate.query("SELECT id, name FROM category WHERE is_deleted = 0",
                rs -> {
                    result.put(rs.getString("name"), rs.getLong("id"));
                });
        return result;
    }

    private Timestamp toTimestamp(java.time.LocalDateTime value) {
        return value == null ? null : Timestamp.valueOf(value);
    }

    public record BankResult(int success, int failed) {
    }

    /**
     * 导入汇总。
     */
    public record ImportSummary(int total, int success, int failed, int duplicateGroups) {
    }
}
