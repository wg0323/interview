package com.javainterview.user.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 我的页面资料，手机号只返回后四位。
 */
@Schema(description = "小程序用户资料")
@Data
public class AppProfileVO {

    @Schema(description = "用户 ID（字符串形式，防 JS 精度丢失）", type = "string",
            example = "2129394915893608450")
    private Long id;

    @Schema(description = "昵称", example = "用户8f3a2c")
    private String nickname;

    @Schema(description = "头像图片地址，空串表示使用默认头像", example = "")
    private String avatarUrl;

    @Schema(description = "是否已绑定手机号", example = "true")
    private Boolean phoneBound;

    @Schema(description = "手机号后四位，未绑定为空", example = "8000")
    private String phoneLast4;

    @Schema(description = "未读站内消息数", example = "2")
    private Long unreadMessageCount;
}
