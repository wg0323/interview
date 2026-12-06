package com.javainterview.user.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 后台用户详情：资料 + 内容统计。
 */
@Schema(description = "后台用户详情")
@Data
@EqualsAndHashCode(callSuper = true)
public class AdminAppUserDetailVO extends AdminAppUserItemVO {

    @Schema(description = "是否已绑定手机号", example = "true")
    private Boolean phoneBound;

    @Schema(description = "发布面经数", example = "3")
    private Long experienceCount;

    @Schema(description = "发表评论数", example = "12")
    private Long commentCount;
}
