package com.javainterview.user.converter;

import com.javainterview.user.entity.AppUser;
import com.javainterview.user.vo.AppProfileVO;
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
        vo.setPhoneBound(phoneBound(user));
        return vo;
    }

    public static AppProfileVO toProfileVO(AppUser user) {
        AppProfileVO vo = new AppProfileVO();
        vo.setId(user.getId());
        vo.setNickname(user.getNickname());
        vo.setAvatarUrl(user.getAvatarUrl());
        vo.setPhoneBound(phoneBound(user));
        vo.setPhoneLast4(user.getPhoneLast4());
        return vo;
    }

    private static boolean phoneBound(AppUser user) {
        return user.getPhoneHash() != null && !user.getPhoneHash().isEmpty();
    }
}
