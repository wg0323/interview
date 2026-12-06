package com.javainterview.user.converter;

import com.javainterview.user.entity.AppUser;
import com.javainterview.user.vo.AdminAppUserDetailVO;
import com.javainterview.user.vo.AdminAppUserItemVO;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 后台用户对象转换。
 */
public final class AppUserAdminConverter {

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private AppUserAdminConverter() {
    }

    public static AdminAppUserItemVO toItem(AppUser user) {
        AdminAppUserItemVO vo = new AdminAppUserItemVO();
        fill(vo, user);
        return vo;
    }

    public static AdminAppUserDetailVO toDetail(AppUser user, long experienceCount,
                                                long commentCount) {
        AdminAppUserDetailVO vo = new AdminAppUserDetailVO();
        fill(vo, user);
        vo.setPhoneBound(user.getPhoneHash() != null && !user.getPhoneHash().isEmpty());
        vo.setExperienceCount(experienceCount);
        vo.setCommentCount(commentCount);
        return vo;
    }

    private static void fill(AdminAppUserItemVO vo, AppUser user) {
        vo.setId(user.getId());
        vo.setNickname(user.getNickname());
        vo.setAvatarUrl(user.getAvatarUrl());
        vo.setPhoneLast4(user.getPhoneLast4());
        vo.setStatus(user.getStatus());
        vo.setMuteUntil(timeText(user.getMuteUntil()));
        vo.setLastLoginTime(timeText(user.getLastLoginTime()));
        vo.setCreateTime(timeText(user.getCreateTime()));
    }

    private static String timeText(LocalDateTime time) {
        return time == null ? "" : TIME_FORMAT.format(time);
    }
}
