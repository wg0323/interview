package com.javainterview.user.converter;

import com.javainterview.user.entity.AppUser;
import com.javainterview.user.vo.AppUserVO;

/**
 * 小程序用户对象转换，显式映射避免敏感字段被同名拷贝带出。
 */
public final class AppUserConverter {

    private AppUserConverter() {
    }

    public static AppUserVO toVO(AppUser user) {
        AppUserVO vo = new AppUserVO();
        vo.setId(user.getId());
        vo.setNickname(user.getNickname());
        vo.setAvatarUrl(user.getAvatarUrl());
        vo.setPhoneBound(user.getPhoneHash() != null && !user.getPhoneHash().isEmpty());
        return vo;
    }
}
