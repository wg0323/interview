package com.javainterview.tools.importtool;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

/**
 * 解析后的题目。
 */
@Getter
@Builder
public class ParsedQuestion {

    private final String title;
    private final String sourceQuestionId;
    private final String sourceUrl;
    private final int difficulty;
    private final int type;
    private final int answerSourceType;
    private final List<String> tags;
    private final String answerMd;
    private final String answerText;
}
