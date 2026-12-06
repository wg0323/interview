package com.javainterview.search.dto;

import java.util.List;
import lombok.Data;

/**
 * 题目搜索文档，字段与导入脚本写入 search_outbox 的 payload 保持一致。
 */
@Data
public class QuestionDocumentDTO {

    private Long id;

    private Long categoryId;

    private String title;

    private Integer difficulty;

    private Integer type;

    private Integer status;

    private List<String> tags;

    private String answerText;
}
