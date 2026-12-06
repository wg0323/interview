package com.javainterview.auth.vo;

import com.javainterview.user.vo.AppUserVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 小程序登录结果。
 */
@Schema(description = "小程序登录结果")
@Data
public class AppLoginVO {

    @Schema(description = "访问令牌，请求头 Authorization: Bearer {token}", example = "eyJhbGciOiJIUzI1NiJ9...")
    private String accessToken;

    @Schema(description = "有效期（秒）", example = "604800")
    private Integer expiresIn;

    @Schema(description = "用户资料")
    private AppUserVO user;
}
