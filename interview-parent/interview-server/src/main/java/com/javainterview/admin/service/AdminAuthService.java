package com.javainterview.admin.service;

import com.javainterview.admin.dto.AdminLoginDTO;
import com.javainterview.admin.vo.AdminLoginVO;

/**
 * 管理后台认证。
 */
public interface AdminAuthService {

    AdminLoginVO login(AdminLoginDTO dto, String clientIp);

    void logout();
}
