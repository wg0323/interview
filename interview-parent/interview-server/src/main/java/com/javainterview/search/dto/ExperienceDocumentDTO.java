package com.javainterview.search.dto;

import java.util.List;
import lombok.Data;

/**
 * 面经搜索文档，与 experience_v2 映射字段一致。
 */
@Data
public class ExperienceDocumentDTO {

    private Long id;

    private String title;

    private String content;

    private String company;

    private String role;

    private String interviewDate;

    private String round;

    private String result;

    private List<String> tags;

    private Integer likeCount;

    private Integer commentCount;

    private Integer status;
}
