package com.javainterview.admin.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 管理后台账号，与 C 端账号体系隔离。
 */
@Data
@TableName("admin_user")
public class AdminUser {

    @TableId
    private Long id;

    private String username;

    private String passwordHash;

    private Integer status;

    private LocalDateTime lastLoginTime;

    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
