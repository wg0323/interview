package com.javainterview.importer.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.javainterview.audit.constant.AuditTargetType;
import com.javainterview.audit.service.AuditLogService;
import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.importer.service.AdminImportService;
import com.javainterview.importer.vo.ImportCommitVO;
import com.javainterview.importer.vo.ImportPreviewVO;
import com.javainterview.tools.importtool.BankImporter;
import com.javainterview.tools.importtool.MarkdownBankParser;
import com.javainterview.tools.importtool.ParsedBank;
import com.javainterview.tools.importtool.ParsedQuestion;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * 后台导入实现：预览只解析不写库；提交按 source_question_id upsert，天然幂等。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminImportServiceImpl implements AdminImportService {

    private static final long MAX_FILE_BYTES = 5L * 1024 * 1024;

    private final MarkdownBankParser parser;
    private final BankImporter bankImporter;
    private final JdbcTemplate jdbcTemplate;
    private final AuditLogService auditLogService;
    private final ObjectMapper objectMapper;

    @Override
    public ImportPreviewVO preview(MultipartFile file) {
        ParsedBank bank = parseFile(file);
        Long categoryId = findCategoryId(bank.getCategoryName());
        List<String> sourceIds = bank.getQuestions().stream()
                .map(ParsedQuestion::getSourceQuestionId)
                .toList();
        int existing = countExisting(sourceIds);
        int relativeImages = countRelativeImages(bank);

        ImportPreviewVO vo = new ImportPreviewVO();
        vo.setFileName(bank.getFileName());
        vo.setBankName(bank.getBankName());
        vo.setCategoryName(bank.getCategoryName());
        vo.setCategoryExists(categoryId != null);
        vo.setTotal(bank.getQuestions().size());
        vo.setExistingCount(existing);
        vo.setRelativeImageCount(relativeImages);
        vo.setSamples(bank.getQuestions().stream()
                .limit(5)
                .map(ParsedQuestion::getTitle)
                .toList());
        return vo;
    }

    @Override
    public ImportCommitVO commit(MultipartFile file, Long adminId, String ip) {
        ParsedBank bank = parseFile(file);
        Long categoryId = findCategoryId(bank.getCategoryName());
        if (categoryId == null) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(),
                    "分类不存在：" + bank.getCategoryName());
        }
        int relativeImages = countRelativeImages(bank);
        if (relativeImages > 0) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(),
                    "答案包含 " + relativeImages + " 处本地图片引用（images/...），"
                            + "请先上传图片并改为 URL 后再导入");
        }

        List<String> duplicates = new ArrayList<>();
        Map<String, String> seenSourceIds = new LinkedHashMap<>();
        BankImporter.BankResult result =
                bankImporter.importBank(bank, categoryId, duplicates, seenSourceIds);
        bankImporter.writeImportLog(bank, result, duplicates, adminId);
        recordAudit(adminId, bank, result, ip);

        ImportCommitVO vo = new ImportCommitVO();
        vo.setCategoryName(bank.getCategoryName());
        vo.setTotal(bank.getQuestions().size());
        vo.setSuccess(result.success());
        vo.setFailed(result.failed());
        vo.setDuplicateGroups(duplicates.size());
        log.info("后台导入完成: bank={}, total={}, success={}, failed={}, adminId={}",
                bank.getBankName(), vo.getTotal(), vo.getSuccess(), vo.getFailed(), adminId);
        return vo;
    }

    private ParsedBank parseFile(MultipartFile file) {
        String original = file.getOriginalFilename();
        if (original == null || !original.toLowerCase().endsWith(".md")) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "仅支持 Markdown（.md）文件");
        }
        if (file.getSize() > MAX_FILE_BYTES) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "文件不能超过 5MB");
        }
        Path tempFile = null;
        try {
            Path dir = Files.createTempDirectory("interview-import-");
            tempFile = dir.resolve(original);
            file.transferTo(tempFile);
            return parser.parse(tempFile);
        } catch (IOException exception) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "文件读取失败");
        } finally {
            cleanup(tempFile);
        }
    }

    private void cleanup(Path tempFile) {
        if (tempFile == null) {
            return;
        }
        try {
            Files.deleteIfExists(tempFile);
            Files.deleteIfExists(tempFile.getParent());
        } catch (IOException exception) {
            log.warn("导入临时文件清理失败: {}", tempFile, exception);
        }
    }

    private Long findCategoryId(String name) {
        List<Long> ids = jdbcTemplate.queryForList(
                "SELECT id FROM category WHERE name = ? AND is_deleted = 0",
                Long.class, name);
        return ids.isEmpty() ? null : ids.get(0);
    }

    private int countExisting(List<String> sourceIds) {
        if (sourceIds.isEmpty()) {
            return 0;
        }
        String placeholders = String.join(",", Collections.nCopies(sourceIds.size(), "?"));
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM question WHERE source_question_id IN (" + placeholders + ")",
                Integer.class, sourceIds.toArray());
        return count == null ? 0 : count;
    }

    private int countRelativeImages(ParsedBank bank) {
        int count = 0;
        for (ParsedQuestion question : bank.getQuestions()) {
            Matcher matcher = parser.imageMatcher(
                    question.getAnswerMd() == null ? "" : question.getAnswerMd());
            while (matcher.find()) {
                count++;
            }
        }
        return count;
    }

    private void recordAudit(Long adminId, ParsedBank bank, BankImporter.BankResult result,
                             String ip) {
        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("bank", bank.getBankName());
        detail.put("total", bank.getQuestions().size());
        detail.put("success", result.success());
        detail.put("failed", result.failed());
        try {
            auditLogService.record(adminId, "question.import", AuditTargetType.NONE, 0L,
                    objectMapper.writeValueAsString(detail), ip);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("导入审计序列化失败", exception);
        }
    }
}
