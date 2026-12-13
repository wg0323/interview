package com.javainterview.user.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.example.auth.core.session.SessionService;
import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.common.util.PhoneUtils;
import com.javainterview.content.enums.ContentCheckResult;
import com.javainterview.content.service.ContentSecurityService;
import com.javainterview.user.constant.UserStatus;
import com.javainterview.user.entity.AppUser;
import com.javainterview.user.mapper.AppUserMapper;
import com.javainterview.user.service.AppUserService;
import com.javainterview.user.utils.NicknameUtils;
import com.javainterview.user.utils.PhoneCrypto;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

/**
 * 小程序用户业务实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AppUserServiceImpl extends ServiceImpl<AppUserMapper, AppUser>
        implements AppUserService {

    private static final String DELETED_NICKNAME = "已注销用户";
    private static final String DELETED_OPENID_PREFIX = "deleted:";

    private final PhoneCrypto phoneCrypto;
    private final ContentSecurityService contentSecurityService;
    /** SessionService 反向依赖 AuthStateProvider → AppUserService，用 Provider 延迟取避免循环依赖 */
    private final ObjectProvider<SessionService> sessionServiceProvider;

    @Override
    public AppUser findOrCreateByOpenid(String openid) {
        AppUser user = lambdaQuery().eq(AppUser::getOpenid, openid).one();
        if (user == null) {
            user = createUser(openid);
        }
        AppUser loginTime = new AppUser();
        loginTime.setId(user.getId());
        loginTime.setLastLoginTime(LocalDateTime.now());
        updateById(loginTime);
        return user;
    }

    @Override
    public AppUser updateAvatar(Long userId, String avatarUrl) {
        AppUser user = getActive(userId);
        AppUser update = new AppUser();
        update.setId(userId);
        update.setAvatarUrl(avatarUrl);
        updateById(update);
        user.setAvatarUrl(avatarUrl);
        return user;
    }

    @Override
    public AppUser getActive(Long userId) {
        AppUser user = getById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), "用户不存在或已注销");
        }
        if (user.getStatus() != null && user.getStatus() == UserStatus.BANNED) {
            throw new BizException(ErrorCode.FORBIDDEN.getCode(), "账号已被封禁");
        }
        return user;
    }

    @Override
    public AppUser bindPhone(Long userId, String phone) {
        if (!PhoneUtils.isValid(phone)) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "手机号格式不正确");
        }
        AppUser user = getActive(userId);
        String phoneHash = phoneCrypto.hash(phone);
        AppUser occupied = lambdaQuery()
                .eq(AppUser::getPhoneHash, phoneHash)
                .ne(AppUser::getId, userId)
                .one();
        if (occupied != null) {
            throw new BizException(ErrorCode.PHONE_ALREADY_BOUND.getCode(),
                    ErrorCode.PHONE_ALREADY_BOUND.getMessage());
        }
        AppUser update = new AppUser();
        update.setId(userId);
        update.setPhoneCipher(phoneCrypto.encrypt(phone));
        update.setPhoneHash(phoneHash);
        update.setPhoneLast4(phone.substring(phone.length() - 4));
        try {
            updateById(update);
        } catch (DuplicateKeyException exception) {
            throw new BizException(ErrorCode.PHONE_ALREADY_BOUND.getCode(),
                    ErrorCode.PHONE_ALREADY_BOUND.getMessage());
        }
        user.setPhoneCipher(update.getPhoneCipher());
        user.setPhoneHash(phoneHash);
        user.setPhoneLast4(update.getPhoneLast4());
        log.info("手机号绑定: userId={}", userId);
        return user;
    }

    @Override
    public AppUser updateNickname(Long userId, String nickname) {
        AppUser user = getActive(userId);
        String trimmed = nickname.trim();
        if (contentSecurityService.checkText(user.getOpenid(), trimmed)
                != ContentCheckResult.PASS) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "昵称不符合社区规范，请修改");
        }
        AppUser update = new AppUser();
        update.setId(userId);
        update.setNickname(trimmed);
        updateById(update);
        user.setNickname(trimmed);
        return user;
    }

    @Override
    public void punish(Long userId, String type) {
        AppUser user = getById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), "用户不存在");
        }
        LocalDateTime now = LocalDateTime.now();
        switch (type) {
            case "warn" -> {
                return;
            }
            case "mute7" -> applyMute(userId, now.plusDays(7));
            case "mute30" -> applyMute(userId, now.plusDays(30));
            case "muteForever" -> applyMute(userId, null);
            case "ban" -> {
                lambdaUpdate()
                        .eq(AppUser::getId, userId)
                        .set(AppUser::getStatus, UserStatus.BANNED)
                        .set(AppUser::getMuteUntil, null)
                        .update();
                sessionServiceProvider.getObject().revokeUser(userId, "ADMIN");
            }
            case "unban" -> lambdaUpdate()
                    .eq(AppUser::getId, userId)
                    .set(AppUser::getStatus, UserStatus.NORMAL)
                    .set(AppUser::getMuteUntil, null)
                    .update();
            default -> throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "处罚类型不合法");
        }
        log.info("用户处罚: userId={}, type={}", userId, type);
    }

    private void applyMute(Long userId, LocalDateTime muteUntil) {
        lambdaUpdate()
                .eq(AppUser::getId, userId)
                .set(AppUser::getStatus, UserStatus.MUTED)
                .set(AppUser::getMuteUntil, muteUntil)
                .update();
    }

    @Override
    public void ensureCanPublish(Long userId) {
        AppUser user = getActive(userId);
        if (user.getPhoneHash() == null || user.getPhoneHash().isEmpty()) {
            throw new BizException(ErrorCode.FORBIDDEN.getCode(), "请先绑定手机号后再发布");
        }
        if (user.getStatus() != null && user.getStatus() == UserStatus.MUTED) {
            boolean expired = user.getMuteUntil() != null
                    && !user.getMuteUntil().isAfter(LocalDateTime.now());
            if (!expired) {
                throw new BizException(ErrorCode.FORBIDDEN.getCode(), "账号已被禁言，暂时无法发布");
            }
        }
    }

    @Override
    public void deactivate(Long userId) {
        getActive(userId);
        lambdaUpdate()
                .eq(AppUser::getId, userId)
                .set(AppUser::getOpenid, DELETED_OPENID_PREFIX + userId)
                .set(AppUser::getUnionid, null)
                .set(AppUser::getPhoneCipher, null)
                .set(AppUser::getPhoneHash, null)
                .set(AppUser::getPhoneLast4, null)
                .set(AppUser::getNickname, DELETED_NICKNAME)
                .set(AppUser::getAvatarUrl, "")
                .set(AppUser::getMuteUntil, null)
                .set(AppUser::getIsDeleted, 1)
                .update();
        log.info("账号注销: userId={}", userId);
    }

    private AppUser createUser(String openid) {
        AppUser user = new AppUser();
        user.setOpenid(openid);
        user.setNickname(NicknameUtils.randomNickname());
        user.setAvatarUrl("");
        user.setStatus(UserStatus.NORMAL);
        try {
            save(user);
            return user;
        } catch (DuplicateKeyException exception) {
            AppUser existing = lambdaQuery().eq(AppUser::getOpenid, openid).one();
            if (existing == null) {
                throw exception;
            }
            return existing;
        }
    }
}
