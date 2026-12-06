package com.javainterview.notification.converter;

import com.javainterview.notification.entity.Notification;
import com.javainterview.notification.vo.NotificationItemVO;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 站内消息转换。
 */
public final class NotificationConverter {

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private NotificationConverter() {
    }

    public static NotificationItemVO toVO(Notification notification) {
        NotificationItemVO vo = new NotificationItemVO();
        vo.setId(notification.getId());
        vo.setType(notification.getType());
        vo.setTitle(notification.getTitle());
        vo.setContent(notification.getContent());
        vo.setTargetType(notification.getTargetType());
        vo.setTargetId(notification.getTargetId());
        vo.setRead(Integer.valueOf(1).equals(notification.getIsRead()));
        vo.setCreateTime(timeText(notification.getCreateTime()));
        return vo;
    }

    public static String timeText(LocalDateTime time) {
        return time == null ? "" : TIME_FORMAT.format(time);
    }
}
