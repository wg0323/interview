package com.javainterview.framework.security;

/**
 * 统一获取当前登录主体，幂等切面与业务接口都从这里取，不直接信任客户端自报身份。
 */
public interface CurrentUserProvider {

    LoginUser getLoginUser();

    String getUserId();
}
