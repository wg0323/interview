package com.javainterview.auth.service;

import com.javainterview.auth.dto.AppLoginDTO;
import com.javainterview.auth.vo.AppLoginVO;

/**
 * 小程序认证。
 */
public interface AppAuthService {

    AppLoginVO login(AppLoginDTO dto);

    void logout();

    /**
     * 注销当前账号：匿名化用户资料并立即撤销令牌。
     */
    void deactivateAccount();
}
