package com.javainterview.auth.service.impl;

import com.javainterview.auth.dto.AppLoginDTO;
import com.javainterview.auth.service.AppAuthService;
import com.javainterview.auth.vo.AppLoginVO;
import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.framework.security.CurrentUserProvider;
import com.javainterview.framework.security.IssuedToken;
import com.javainterview.framework.security.JwtTokenService;
import com.javainterview.framework.security.LoginUser;
import com.javainterview.framework.security.LoginUserType;
import com.javainterview.framework.security.TokenStore;
import com.javainterview.user.constant.UserStatus;
import com.javainterview.user.converter.AppUserConverter;
import com.javainterview.user.entity.AppUser;
import com.javainterview.user.service.AppUserService;
import com.javainterview.wechat.client.WechatClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 小程序认证实现：code 换 openid，首次登录自动建号，签发可撤销 JWT。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AppAuthServiceImpl implements AppAuthService {

    private final WechatClient wechatClient;
    private final AppUserService appUserService;
    private final JwtTokenService jwtTokenService;
    private final TokenStore tokenStore;
    private final CurrentUserProvider currentUserProvider;

    @Override
    public AppLoginVO login(AppLoginDTO dto) {
        String openid = wechatClient.getOpenid(dto.getCode());
        AppUser user = appUserService.findOrCreateByOpenid(openid);
        if (user.getStatus() != null && user.getStatus() == UserStatus.BANNED) {
            throw new BizException(ErrorCode.FORBIDDEN.getCode(), "账号已被封禁");
        }
        LoginUser loginUser = new LoginUser(LoginUserType.APP, user.getId(),
                user.getNickname(), null);
        IssuedToken issuedToken = jwtTokenService.issue(loginUser);
        AppLoginVO vo = new AppLoginVO();
        vo.setAccessToken(issuedToken.token());
        vo.setExpiresIn(issuedToken.expiresInSeconds());
        vo.setUser(AppUserConverter.toVO(user));
        log.info("小程序用户登录: userId={}", user.getId());
        return vo;
    }

    @Override
    public void logout() {
        LoginUser loginUser = currentUserProvider.getLoginUser();
        if (loginUser != null) {
            tokenStore.remove(loginUser.tokenId());
        }
    }

    @Override
    public void deactivateAccount() {
        LoginUser loginUser = currentUserProvider.getLoginUser();
        if (loginUser == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED.getCode(), "未登录");
        }
        appUserService.deactivate(loginUser.id());
        tokenStore.remove(loginUser.tokenId());
    }
}
