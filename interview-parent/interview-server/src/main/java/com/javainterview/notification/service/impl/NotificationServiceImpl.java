package com.javainterview.notification.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.javainterview.common.response.PageResult;
import com.javainterview.common.util.PageUtils;
import com.javainterview.notification.converter.NotificationConverter;
import com.javainterview.notification.entity.Notification;
import com.javainterview.notification.mapper.NotificationMapper;
import com.javainterview.notification.service.NotificationService;
import com.javainterview.notification.vo.NotificationItemVO;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 站内消息实现：标题 100 字、正文 500 字截断，写入不阻塞业务。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl extends ServiceImpl<NotificationMapper, Notification>
        implements NotificationService {

    private static final int TITLE_MAX_LENGTH = 100;
    private static final int CONTENT_MAX_LENGTH = 500;

    @Override
    public void push(Long userId, int type, String title, String content, int targetType,
                     Long targetId) {
        if (userId == null) {
            return;
        }
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setType(type);
        notification.setTitle(truncate(title, TITLE_MAX_LENGTH));
        notification.setContent(truncate(content, CONTENT_MAX_LENGTH));
        notification.setTargetType(targetType);
        notification.setTargetId(targetId);
        notification.setIsRead(0);
        notification.setCreateTime(LocalDateTime.now());
        save(notification);
    }

    @Override
    public PageResult<NotificationItemVO> pageMine(Long userId, Boolean unreadOnly,
                                                   Integer pageNo, Integer pageSize) {
        int resolvedPageNo = PageUtils.resolvePageNo(pageNo);
        int resolvedPageSize = PageUtils.resolvePageSize(pageSize);
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId);
        if (Boolean.TRUE.equals(unreadOnly)) {
            wrapper.eq(Notification::getIsRead, 0);
        }
        wrapper.orderByDesc(Notification::getCreateTime).orderByDesc(Notification::getId);
        IPage<Notification> page = page(new Page<>(resolvedPageNo, resolvedPageSize), wrapper);
        List<NotificationItemVO> records = page.getRecords().stream()
                .map(NotificationConverter::toVO)
                .toList();
        return PageResult.of((int) page.getTotal(), resolvedPageNo, resolvedPageSize, records);
    }

    @Override
    public long countUnread(Long userId) {
        return count(new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, userId)
                .eq(Notification::getIsRead, 0));
    }

    @Override
    public void readAll(Long userId) {
        lambdaUpdate()
                .eq(Notification::getUserId, userId)
                .eq(Notification::getIsRead, 0)
                .set(Notification::getIsRead, 1)
                .update();
    }

    private String truncate(String value, int maxLength) {
        if (value == null) {
            return "";
        }
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }
}
