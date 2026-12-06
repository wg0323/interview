package com.javainterview.paper.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Data;

/**
 * 生成题单参数。
 */
@Schema(description = "生成题单参数")
@Data
public class PaperCreateDTO {

    @Schema(description = "所选分类 ID，1~20 个", requiredMode = Schema.RequiredMode.REQUIRED,
            example = "[\"1\", \"2\"]")
    @NotEmpty(message = "请至少选择一个分类")
    @Size(max = 20, message = "分类最多选择 20 个")
    private List<Long> categoryIds;

    @Schema(description = "题目数量，仅支持 5 / 10 / 20", requiredMode = Schema.RequiredMode.REQUIRED,
            example = "10")
    @NotNull(message = "题目数量不能为空")
    private Integer count;
}
