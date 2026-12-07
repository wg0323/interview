package com.javainterview.importer.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 题库导入提交结果。
 */
@Schema(description = "题库导入提交结果")
@Data
public class ImportCommitVO {

    @Schema(description = "分类名")
    private String categoryName;

    @Schema(description = "解析题目总数")
    private Integer total;

    @Schema(description = "成功题数")
    private Integer success;

    @Schema(description = "失败题数")
    private Integer failed;

    @Schema(description = "文件内重复组数")
    private Integer duplicateGroups;
}
