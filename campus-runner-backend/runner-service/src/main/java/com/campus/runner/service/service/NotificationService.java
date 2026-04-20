package com.campus.runner.service.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.runner.service.entity.UserNotification;
import com.campus.runner.service.vo.NotificationVO;

public interface NotificationService extends IService<UserNotification> {

    void sendNotification(Long userId, Integer type, String title, String content, String extraData);

    Page<NotificationVO> getUserNotifications(Long userId, Integer pageNum, Integer pageSize);

    void markAsRead(Long notificationId, Long userId);

    void markAllAsRead(Long userId);
}
