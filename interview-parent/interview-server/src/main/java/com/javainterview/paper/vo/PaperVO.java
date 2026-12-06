package com.javainterview.paper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/**
 * 题单详情；全文与覆盖标记仅在生成接口返回，详情接口为 null。
 */
@Schema(description = "题单详情")
@Data
public class PaperVO {

    @Schema(description = "题单 ID（字符串形式，防 JS 精度丢失）", type = "string",
            example = "2129394915893608450")
    private Long id;

    @Schema(description = "所选分类 ID", type = "array", example = "[\"1\", \"2\"]")
    private List<Long> categoryIds;

    @Schema(description = "实际题目数量，题量不足时小于所选数量", example = "10")
    private Integer itemCount;

    @Schema(description = "题单条目，按展示顺序")
    private List<PaperItemVO> items;

    @Schema(description = "是否覆盖全部所选分类；仅生成接口返回", example = "false")
    private Boolean hasFullCategoryCoverage;

    @Schema(description = "所选分类题量是否不足；仅生成接口返回", example = "false")
    private Boolean shortage;

    @Schema(description = "生成时间", example = "2026-12-06 20:10:00")
    private LocalDateTime createTime;
}
