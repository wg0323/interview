package com.javainterview.framework.security;

/**
 * 登录主体类型，决定 JWT 角色与接口访问范围。
 */
public enum LoginUserType {

    /** 微信小程序用户 */
    APP,

    /** 管理后台管理员 */
    ADMIN
}
