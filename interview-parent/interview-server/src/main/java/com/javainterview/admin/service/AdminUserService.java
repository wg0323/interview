package com.javainterview.admin.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.javainterview.admin.entity.AdminUser;

/**
 * 管理员业务。
 */
public interface AdminUserService extends IService<AdminUser> {

    AdminUser getByUsername(String username);
}
