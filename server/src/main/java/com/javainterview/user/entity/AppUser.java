package com.javainterview.user.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 小程序用户，手机号以密文与哈希存储。
 */
@Data
@TableName("app_user")
public class AppUser {

    @TableId
    private Long id;

    private String openid;

    private String unionid;

    private String nickname;

    private String avatarUrl;

    private String phoneCipher;

    private String phoneHash;

    private String phoneLast4;

    private Integer status;

    private LocalDateTime muteUntil;

    private LocalDateTime lastLoginTime;

    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
