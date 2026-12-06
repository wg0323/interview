package com.javainterview.notification.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.javainterview.common.response.PageResult;
import com.javainterview.notification.entity.Notification;
import com.javainterview.notification.vo.NotificationItemVO;

/**
 * 站内消息业务：写入、分页、未读数与全部已读。
 */
public interface NotificationService extends IService<Notification> {

    /**
     * 写入一条站内消息；接收人不存在或为空时忽略。
     */
    void push(Long userId, int type, String title, String content, int targetType, Long targetId);

    PageResult<NotificationItemVO> pageMine(Long userId, Boolean unreadOnly, Integer pageNo,
                                            Integer pageSize);

    long countUnread(Long userId);

    void readAll(Long userId);
}
