package com.javainterview.tools.importtool;

import com.javainterview.common.util.MarkdownUtils;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/**
 * 解析单个题库 Markdown：只按二级数字标题切题，正文里的 ## 小节不切。
 */
@Component
public class MarkdownBankParser {

    private static final Pattern QUESTION_HEADING = Pattern.compile("^## (\\d+)\\. (.+)$");
    private static final Pattern DIFFICULTY_LINE = Pattern.compile("^- 难度：(.+)$");
    private static final Pattern TAG_LINE = Pattern.compile("^- 标签：(.+)$");
    private static final Pattern LINK_LINE = Pattern.compile("^- 链接：(\\S+)$");
    private static final Pattern QUESTION_ID = Pattern.compile("/question/(\\d+)");
    private static final Pattern IMAGE_REF = Pattern.compile("!\\[([^\\]]*)\\]\\((images/[^)]+)\\)");
    private static final DateTimeFormatter FETCH_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private static final Map<String, String> CATEGORY_BY_BANK = Map.ofEntries(
            Map.entry("Java 基础面试题", "Java 基础"),
            Map.entry("Java 集合面试题", "集合"),
            Map.entry("Java 并发面试题", "并发"),
            Map.entry("Java 虚拟机面试题", "JVM"),
            Map.entry("MySQL 面试题", "MySQL"),
            Map.entry("Redis 面试题", "Redis"),
            Map.entry("MyBatis 面试题", "MyBatis"),
            Map.entry("Spring 面试题", "Spring"),
            Map.entry("SpringBoot 面试题", "SpringBoot"),
            Map.entry("SpringCloud 面试题", "SpringCloud"),
            Map.entry("消息队列面试题", "消息队列"),
            Map.entry("计算机网络面试题", "计算机网络"),
            Map.entry("设计模式面试题", "设计模式"),
            Map.entry("后端场景面试题", "后端场景"),
            Map.entry("后端系统设计面试题", "后端系统设计")
    );

    private static final Map<String, String> TAG_ALIAS = Map.ofEntries(
            Map.entry("Java基础", "Java基础"),
            Map.entry("Java 基础", "Java基础"),
            Map.entry("Java并发", "并发"),
            Map.entry("Java 集合", "集合"),
            Map.entry("Mybatis", "MyBatis"),
            Map.entry("Mybatis-plus", "MyBatis-Plus"),
            Map.entry("Spring Boot", "SpringBoot"),
            Map.entry("Spring Cloud", "SpringCloud"),
            Map.entry("网络", "计算机网络"),
            Map.entry("数据库", "数据库")
    );

    public ParsedBank parse(Path file) throws IOException {
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        String fileName = file.getFileName().toString();
        int split = fileName.lastIndexOf('_');
        String bankName = split > 0 ? fileName.substring(0, split) : fileName;
        String bankId = split > 0 ? fileName.substring(split + 1).replace(".md", "") : "";
        String sourceUrl = findHeader(lines, "> 来源：");
        LocalDateTime fetchedAt = parseFetchTime(findHeader(lines, "> 抓取时间："));
        String categoryName = CATEGORY_BY_BANK.getOrDefault(bankName, "Java 基础");

        List<Integer> starts = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            if (QUESTION_HEADING.matcher(lines.get(i)).matches()) {
                starts.add(i);
            }
        }

        List<ParsedQuestion> questions = new ArrayList<>();
        for (int i = 0; i < starts.size(); i++) {
            int start = starts.get(i);
            int end = i + 1 < starts.size() ? starts.get(i + 1) : lines.size();
            ParsedQuestion question = parseQuestion(lines.subList(start, end));
            if (question != null) {
                questions.add(question);
            }
        }

        return ParsedBank.builder()
                .fileName(fileName)
                .bankName(bankName)
                .bankId(bankId)
                .sourceUrl(sourceUrl)
                .fetchedAt(fetchedAt)
                .categoryName(categoryName)
                .questions(questions)
                .build();
    }

    public Matcher imageMatcher(String text) {
        return IMAGE_REF.matcher(text);
    }

    private ParsedQuestion parseQuestion(List<String> block) {
        Matcher heading = QUESTION_HEADING.matcher(block.get(0));
        if (!heading.matches()) {
            return null;
        }
        String title = heading.group(2).trim();
        String difficultyText = null;
        String tagsText = null;
        String link = null;
        int bodyStart = -1;
        for (int i = 1; i < block.size(); i++) {
            String line = block.get(i);
            if (line.startsWith("### 答案")) {
                bodyStart = i + 1;
                break;
            }
            Matcher difficulty = DIFFICULTY_LINE.matcher(line);
            if (difficulty.matches()) {
                difficultyText = difficulty.group(1).trim();
                continue;
            }
            Matcher tags = TAG_LINE.matcher(line);
            if (tags.matches()) {
                tagsText = tags.group(1).trim();
                continue;
            }
            Matcher linkMatcher = LINK_LINE.matcher(line);
            if (linkMatcher.matches()) {
                link = linkMatcher.group(1).trim();
            }
        }
        if (bodyStart < 0) {
            return null;
        }

        String rawBody = String.join("\n", block.subList(bodyStart, block.size()));
        String sourceQuestionId = null;
        if (link != null) {
            Matcher idMatcher = QUESTION_ID.matcher(link);
            if (idMatcher.find()) {
                sourceQuestionId = idMatcher.group(1);
            }
        }
        if (sourceQuestionId == null) {
            return null;
        }

        String answerMd = cleanBody(rawBody);
        List<String> tags = normalizeTags(tagsText);
        int answerSourceType = rawBody.contains("本题为平台 VIP 内容") ? 2
                : rawBody.contains("AI 补充") ? 1 : 0;

        return ParsedQuestion.builder()
                .title(title)
                .sourceQuestionId(sourceQuestionId)
                .sourceUrl(link)
                .difficulty(toDifficulty(difficultyText))
                .type(inferType(tags))
                .answerSourceType(answerSourceType)
                .tags(tags)
                .answerMd(answerMd)
                .answerText(MarkdownUtils.extractAnswerText(answerMd))
                .build();
    }

    private String cleanBody(String rawBody) {
        List<String> out = new ArrayList<>();
        boolean inCode = false;
        for (String line : rawBody.split("\n", -1)) {
            String trimmed = line.trim();
            if (trimmed.startsWith("```")) {
                inCode = !inCode;
                out.add(line);
                continue;
            }
            if (inCode) {
                out.add(line);
                continue;
            }
            if (trimmed.equals("### 答案") || trimmed.equals("---")) {
                continue;
            }
            if (trimmed.startsWith("> 说明：本题为平台 VIP 内容")) {
                continue;
            }
            if (trimmed.contains("以下为 AI 补充的延伸内容")) {
                continue;
            }
            if (trimmed.startsWith("> 详细解答可以看")) {
                continue;
            }
            if (trimmed.matches("^[*-]\\s*\\[[^\\]]+\\]\\(https?://(www\\.)?mianshiya\\.com.*")) {
                continue;
            }
            if (trimmed.equals("### 扩展知识（AI 补充）")) {
                out.add("### 扩展知识");
                continue;
            }
            String cleaned = trimmed.replaceAll(
                    "\\[([^\\]]+)\\]\\(https?://(www\\.)?mianshiya\\.com[^)]*\\)", "$1");
            out.add(cleaned);
        }
        while (!out.isEmpty() && out.get(out.size() - 1).isBlank()) {
            out.remove(out.size() - 1);
        }
        String joined = String.join("\n", out);
        return joined.replaceAll("\\n{3,}", "\n\n").trim();
    }

    private List<String> normalizeTags(String tagsText) {
        Set<String> tags = new LinkedHashSet<>();
        if (tagsText != null) {
            for (String raw : tagsText.split("[、,，]")) {
                String tag = raw.trim();
                if (tag.isEmpty() || "后端".equals(tag) || "编程导航".equals(tag)) {
                    continue;
                }
                tag = TAG_ALIAS.getOrDefault(tag, tag);
                tags.add(tag);
                if (tags.size() >= 3) {
                    break;
                }
            }
        }
        return new ArrayList<>(tags);
    }

    private int toDifficulty(String text) {
        if (text == null) {
            return 2;
        }
        return switch (text) {
            case "简单" -> 1;
            case "困难" -> 3;
            default -> 2;
        };
    }

    private int inferType(List<String> tags) {
        if (tags.contains("排查题") || tags.stream().anyMatch(tag -> tag.contains("排查"))) {
            return 3;
        }
        if (tags.contains("场景题") || tags.contains("系统设计")) {
            return 2;
        }
        return 1;
    }

    private String findHeader(List<String> lines, String prefix) {
        return lines.stream()
                .filter(line -> line.startsWith(prefix))
                .findFirst()
                .map(line -> line.substring(prefix.length()).trim())
                .orElse(null);
    }

    private LocalDateTime parseFetchTime(String text) {
        if (text == null) {
            return null;
        }
        try {
            return LocalDateTime.parse(text, FETCH_TIME);
        } catch (RuntimeException exception) {
            return null;
        }
    }
}
