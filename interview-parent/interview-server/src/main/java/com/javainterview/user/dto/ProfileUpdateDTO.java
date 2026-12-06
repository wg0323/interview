package com.javainterview.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 修改个人资料参数。
 */
@Schema(description = "修改个人资料参数")
@Data
public class ProfileUpdateDTO {

    @Schema(description = "昵称，2~16 个字符", example = "想进大厂的阿伟")
    @NotBlank(message = "昵称不能为空")
    @Size(min = 2, max = 16, message = "昵称需为 2~16 个字符")
    private String nickname;
}
