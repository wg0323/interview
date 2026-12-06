package com.javainterview.user.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 小程序用户资料。
 */
@Schema(description = "小程序用户资料")
@Data
public class AppUserVO {

    @Schema(description = "用户 ID（字符串形式，防 JS 精度丢失）", type = "string", example = "2129394915893608450")
    private Long id;

    @Schema(description = "昵称", example = "用户8f3a2c")
    private String nickname;

    @Schema(description = "头像图片地址，空串表示使用默认头像", example = "")
    private String avatarUrl;

    @Schema(description = "是否已绑定手机号", example = "false")
    private Boolean phoneBound;
}
