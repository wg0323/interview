package com.javainterview.question.dto;

import lombok.Data;

/**
 * 分类下已发布题目数量，仅管理后台展示。
 */
@Data
public class CategoryQuestionCountDTO {

    private Long categoryId;

    private Integer questionCount;
}
