package com.javainterview.storage.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 预签名上传结果。
 */
@Schema(description = "预签名上传结果")
@Data
public class PresignResultVO {

    @Schema(description = "预签名 PUT 上传地址")
    private String uploadUrl;

    @Schema(description = "对象 key，上传成功后回传绑定")
    private String objectKey;

    @Schema(description = "公开访问地址")
    private String publicUrl;

    @Schema(description = "上传地址有效期（秒）")
    private Integer expiresIn;
}
