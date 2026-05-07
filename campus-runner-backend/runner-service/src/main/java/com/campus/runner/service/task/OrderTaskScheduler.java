package com.campus.runner.service.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.runner.common.enums.OrderStatusEnum;
import com.campus.runner.service.entity.TaskOrder;
import com.campus.runner.service.entity.User;
import com.campus.runner.service.mapper.TaskOrderMapper;
import com.campus.runner.service.mapper.UserMapper;
import com.campus.runner.service.service.NotificationService;
import com.campus.runner.service.service.WalletService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
@EnableScheduling
public class OrderTaskScheduler {

    private static final Logger logger = LoggerFactory.getLogger(OrderTaskScheduler.class);

    @Autowired
    private TaskOrderMapper orderMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private WalletService walletService;

    @Autowired
    private NotificationService notificationService;

    @Scheduled(fixedRate = 60000)
    public void autoConfirmOrder() {
        LocalDateTime threshold = LocalDateTime.now().minusHours(24);

        List<TaskOrder> orders = orderMapper.selectList(
                new LambdaQueryWrapper<TaskOrder>()
                        .eq(TaskOrder::getStatus, OrderStatusEnum.WAITING_CONFIRM.getCode())
                        .lt(TaskOrder::getDeliveryTime, threshold)
        );

        for (TaskOrder order : orders) {
            try {
                order.setStatus(OrderStatusEnum.COMPLETED.getCode());
                order.setCompleteTime(LocalDateTime.now());
                orderMapper.updateById(order);

                // 解冻并扣除发布者赏金
                walletService.unfreeze(order.getPublisherId(), order.getReward());
                walletService.deduct(order.getPublisherId(), order.getReward(), order.getId(), "任务完成扣款");
                // 收入给接单人
                if (order.getRunnerId() != null) {
                    walletService.income(order.getRunnerId(), order.getActualAmount(), order.getId(), "任务完成收入");

                    // 通知跑腿侠：订单已确认，获得收入
                    notificationService.sendNotification(
                            order.getRunnerId(),
                            2,
                            "订单已完成",
                            "任务已完成，您获得了" + order.getActualAmount() + "元收入",
                            String.valueOf(order.getId())
                    );
                }

                logger.info("订单自动确认完成: {}", order.getOrderNo());
            } catch (Exception e) {
                logger.error("订单自动确认失败: {}", order.getOrderNo(), e);
            }
        }
    }

    @Scheduled(fixedRate = 60000)
    public void cancelTimeoutOrder() {
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(30);

        List<TaskOrder> orders = orderMapper.selectList(
                new LambdaQueryWrapper<TaskOrder>()
                        .eq(TaskOrder::getStatus, OrderStatusEnum.PENDING.getCode())
                        .lt(TaskOrder::getCreateTime, threshold)
        );

        for (TaskOrder order : orders) {
            try {
                order.setStatus(OrderStatusEnum.CANCELLED.getCode());
                order.setCancelReason("超时未接单，系统自动取消");
                order.setCancelTime(LocalDateTime.now());
                orderMapper.updateById(order);

                walletService.unfreeze(order.getPublisherId(), order.getReward());

                logger.info("订单超时自动取消: {}", order.getOrderNo());
            } catch (Exception e) {
                logger.error("订单超时取消失败: {}", order.getOrderNo(), e);
            }
        }
    }

    /**
     * 任务提醒推送 - 向符合条件的跑腿用户推送新任务通知
     * 每5分钟执行一次，扫描最近1小时内发布的新任务
     */
    @Scheduled(fixedRate = 300000)
    public void pushTaskReminders() {
        LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);

        // 查询最近1小时内发布的待接单任务
        List<TaskOrder> newTasks = orderMapper.selectList(
                new LambdaQueryWrapper<TaskOrder>()
                        .eq(TaskOrder::getStatus, OrderStatusEnum.PENDING.getCode())
                        .ge(TaskOrder::getCreateTime, oneHourAgo)
        );

        if (newTasks.isEmpty()) {
            return;
        }

        // 查询有资格接单的跑腿用户（信用分>=60，状态正常）
        List<User> eligibleRunners = userMapper.selectList(
                new LambdaQueryWrapper<User>()
                        .eq(User::getStatus, 1)
                        .ge(User::getCreditScore, 60)
        );

        if (eligibleRunners.isEmpty()) {
            return;
        }

        // 记录已通知的用户，避免重复通知
        Set<Long> notifiedUsers = new HashSet<>();

        for (TaskOrder task : newTasks) {
            for (User runner : eligibleRunners) {
                // 排除任务发布者本人
                if (runner.getId().equals(task.getPublisherId())) {
                    continue;
                }

                // 避免重复通知同一用户（一个用户只会收到一次推送）
                if (notifiedUsers.contains(runner.getId())) {
                    continue;
                }

                try {
                    notificationService.sendNotification(
                            runner.getId(),
                            2,
                            "附近有新任务可接",
                            "有新跑腿任务发布，赏金" + task.getReward() + "元，点击查看详情",
                            String.valueOf(task.getId())
                    );
                    notifiedUsers.add(runner.getId());
                    logger.info("向用户{}推送任务提醒: {}", runner.getId(), task.getOrderNo());
                } catch (Exception e) {
                    logger.error("推送任务提醒失败: userId={}, taskId={}", runner.getId(), task.getId(), e);
                }
            }
        }

        if (!notifiedUsers.isEmpty()) {
            logger.info("任务提醒推送完成，共推送{}个用户", notifiedUsers.size());
        }
    }
}
