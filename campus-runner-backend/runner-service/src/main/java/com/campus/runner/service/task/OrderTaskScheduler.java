package com.campus.runner.service.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.runner.common.enums.OrderStatusEnum;
import com.campus.runner.service.entity.TaskOrder;
import com.campus.runner.service.mapper.TaskOrderMapper;
import com.campus.runner.service.service.WalletService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@EnableScheduling
public class OrderTaskScheduler {

    private static final Logger logger = LoggerFactory.getLogger(OrderTaskScheduler.class);

    @Autowired
    private TaskOrderMapper orderMapper;

    @Autowired
    private WalletService walletService;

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
}
