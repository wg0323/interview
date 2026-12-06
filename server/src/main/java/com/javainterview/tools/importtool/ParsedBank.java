package com.javainterview.tools.importtool;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

/**
 * 解析后的题库文件。
 */
@Getter
@Builder
public class ParsedBank {

    private final String fileName;
    private final String bankName;
    private final String bankId;
    private final String sourceUrl;
    private final LocalDateTime fetchedAt;
    private final String categoryName;
    private final List<ParsedQuestion> questions;
}
