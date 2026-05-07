package com.campus.runner.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.runner.common.exception.BusinessException;
import com.campus.runner.service.entity.UserNotification;
import com.campus.runner.service.mapper.UserNotificationMapper;
import com.campus.runner.service.service.NotificationService;
import com.campus.runner.service.vo.NotificationVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationServiceImpl extends ServiceImpl<UserNotificationMapper, UserNotification> implements NotificationService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendNotification(Long userId, Integer type, String title, String content, String extraData) {
        UserNotification notification = new UserNotification();
        notification.setUserId(userId);
        notification.setType(type);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setExtraData(extraData);
        notification.setIsRead(0);
        save(notification);
    }

    @Override
    public Page<NotificationVO> getUserNotifications(Long userId, Integer pageNum, Integer pageSize) {
        Page<UserNotification> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<UserNotification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserNotification::getUserId, userId)
                .orderByDesc(UserNotification::getCreateTime);

        Page<UserNotification> notificationPage = page(page, wrapper);

        Page<NotificationVO> resultPage = new Page<>();
        BeanUtil.copyProperties(notificationPage, resultPage);

        List<NotificationVO> voList = notificationPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        resultPage.setRecords(voList);

        return resultPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsRead(Long notificationId, Long userId) {
        UserNotification notification = getById(notificationId);
        if (notification == null) {
            throw new BusinessException("通知不存在");
        }
        if (!notification.getUserId().equals(userId)) {
            throw new BusinessException("无权操作");
        }
        notification.setIsRead(1);
        updateById(notification);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAllAsRead(Long userId) {
        lambdaUpdate()
                .eq(UserNotification::getUserId, userId)
                .eq(UserNotification::getIsRead, 0)
                .set(UserNotification::getIsRead, 1)
                .update();
    }

    private NotificationVO convertToVO(UserNotification notification) {
        NotificationVO vo = new NotificationVO();
        BeanUtil.copyProperties(notification, vo);
        vo.setTypeDesc(getTypeDesc(notification.getType()));
        return vo;
    }

    private String getTypeDesc(Integer type) {
        if (type == null) return "未知";
        return switch (type) {
            case 1 -> "系统通知";
            case 2 -> "订单提醒";
            case 3 -> "评价通知";
            case 4 -> "提现通知";
            default -> "其他";
        };
    }
}
