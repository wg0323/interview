package com.javainterview.user.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 后台用户列表项。
 */
@Schema(description = "后台用户列表项")
@Data
public class AdminAppUserItemVO {

    @Schema(description = "用户 ID（字符串形式）", type = "string", example = "2129394915893608450")
    private Long id;

    @Schema(description = "昵称", example = "用户8f3a2c")
    private String nickname;

    @Schema(description = "头像地址", example = "")
    private String avatarUrl;

    @Schema(description = "手机号后四位，未绑定为空", example = "8000")
    private String phoneLast4;

    @Schema(description = "状态：0-正常，1-禁言，2-封禁", example = "0")
    private Integer status;

    @Schema(description = "禁言到期时间，空表示永久或未禁言", example = "2026-12-13 20:00:00")
    private String muteUntil;

    @Schema(description = "最近登录时间", example = "2026-12-06 20:00:00")
    private String lastLoginTime;

    @Schema(description = "注册时间", example = "2026-12-01 10:00:00")
    private String createTime;
}
