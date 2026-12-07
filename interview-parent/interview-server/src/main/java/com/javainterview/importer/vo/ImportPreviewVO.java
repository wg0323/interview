package com.javainterview.importer.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * 题库导入预览结果：只解析不写库。
 */
@Schema(description = "题库导入预览结果")
@Data
public class ImportPreviewVO {

    @Schema(description = "上传文件名")
    private String fileName;

    @Schema(description = "题库名（取自文件名）")
    private String bankName;

    @Schema(description = "解析出的分类名")
    private String categoryName;

    @Schema(description = "分类是否存在")
    private Boolean categoryExists;

    @Schema(description = "解析题目总数")
    private Integer total;

    @Schema(description = "按 source_question_id 已存在的题数")
    private Integer existingCount;

    @Schema(description = "答案中本地图片引用数（images/...）")
    private Integer relativeImageCount;

    @Schema(description = "前 5 道题目标题")
    private List<String> samples;
}
