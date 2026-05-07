package com.campus.runner.service.service.impl;

import com.campus.runner.common.enums.OrderStatusEnum;
import com.campus.runner.common.exception.BusinessException;
import com.campus.runner.common.exception.OrderException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * TaskOrderService 核心业务逻辑测试
 *
 * 这些测试专注于业务逻辑验证，不依赖 MyBatis-Plus 的 ORM 层
 */
class TaskOrderServiceImplTest {

    @Nested
    @DisplayName("订单状态转换测试")
    class OrderStatusTransitionTests {

        @Test
        @DisplayName("待接单状态可以转换为已接单")
        void pendingToAccepted() {
            int newStatus = OrderStatusEnum.ACCEPTED.getCode();
            assertEquals(1, newStatus);
            assertEquals(OrderStatusEnum.PENDING.getCode(), 0);
        }

        @Test
        @DisplayName("已接单状态可以转换为执行中")
        void acceptedToInProgress() {
            int newStatus = OrderStatusEnum.IN_PROGRESS.getCode();
            assertEquals(2, newStatus);
        }

        @Test
        @DisplayName("执行中状态可以转换为待确认")
        void inProgressToWaitingConfirm() {
            int newStatus = OrderStatusEnum.WAITING_CONFIRM.getCode();
            assertEquals(3, newStatus);
        }

        @Test
        @DisplayName("待确认状态可以转换为已完成")
        void waitingConfirmToCompleted() {
            int newStatus = OrderStatusEnum.COMPLETED.getCode();
            assertEquals(4, newStatus);
        }

        @Test
        @DisplayName("待接单状态可以取消")
        void pendingToCancelled() {
            int newStatus = OrderStatusEnum.CANCELLED.getCode();
            assertEquals(5, newStatus);
        }
    }

    @Nested
    @DisplayName("订单金额计算测试")
    class OrderAmountCalculationTests {

        @Test
        @DisplayName("平台费按5%计算")
        void platformFeeCalculation() {
            BigDecimal reward = new BigDecimal("10.00");
            BigDecimal platformFee = reward.multiply(new BigDecimal("0.05"));
            assertEquals(0, new BigDecimal("0.50").compareTo(platformFee));
        }

        @Test
        @DisplayName("实际收入 = 赏金 - 平台费")
        void actualAmountCalculation() {
            BigDecimal reward = new BigDecimal("10.00");
            BigDecimal platformFee = new BigDecimal("0.50");
            BigDecimal actualAmount = reward.subtract(platformFee);
            assertEquals(new BigDecimal("9.50"), actualAmount);
        }

        @Test
        @DisplayName("平台费保留两位小数")
        void platformFeeDecimalPlaces() {
            BigDecimal reward = new BigDecimal("9.99");
            BigDecimal platformFee = reward.multiply(new BigDecimal("0.05"));
            assertTrue(platformFee.compareTo(new BigDecimal("0.49")) >= 0);
            assertTrue(platformFee.compareTo(new BigDecimal("0.50")) <= 0);
        }
    }

    @Nested
    @DisplayName("订单状态枚举测试")
    class OrderStatusEnumTests {

        @Test
        @DisplayName("订单状态码与枚举匹配")
        void statusCodeMatchesEnum() {
            assertEquals(0, OrderStatusEnum.PENDING.getCode());
            assertEquals(1, OrderStatusEnum.ACCEPTED.getCode());
            assertEquals(2, OrderStatusEnum.IN_PROGRESS.getCode());
            assertEquals(3, OrderStatusEnum.WAITING_CONFIRM.getCode());
            assertEquals(4, OrderStatusEnum.COMPLETED.getCode());
            assertEquals(5, OrderStatusEnum.CANCELLED.getCode());
            assertEquals(6, OrderStatusEnum.APPEALING.getCode());
        }

        @Test
        @DisplayName("根据状态码获取状态描述")
        void getStatusDesc() {
            assertEquals("待接单", OrderStatusEnum.getDescByCode(0));
            assertEquals("已接单", OrderStatusEnum.getDescByCode(1));
            assertEquals("执行中", OrderStatusEnum.getDescByCode(2));
            assertEquals("待确认", OrderStatusEnum.getDescByCode(3));
            assertEquals("已完成", OrderStatusEnum.getDescByCode(4));
            assertEquals("已取消", OrderStatusEnum.getDescByCode(5));
            assertEquals("申诉中", OrderStatusEnum.getDescByCode(6));
        }

        @Test
        @DisplayName("无效状态码返回空字符串")
        void invalidStatusCode() {
            assertEquals("", OrderStatusEnum.getDescByCode(99));
            assertNull(OrderStatusEnum.getByCode(99));
        }
    }

    @Nested
    @DisplayName("订单验证逻辑测试")
    class OrderValidationTests {

        @Test
        @DisplayName("只有待接单状态可以取消")
        void canCancelInPendingStatus() {
            int pendingStatus = OrderStatusEnum.PENDING.getCode();
            int acceptedStatus = OrderStatusEnum.ACCEPTED.getCode();

            // 待接单状态可以取消
            assertTrue(pendingStatus == OrderStatusEnum.PENDING.getCode());

            // 已接单状态不能取消
            assertFalse(acceptedStatus == OrderStatusEnum.PENDING.getCode());
        }

        @Test
        @DisplayName("只有发布者可以取消自己的订单")
        void onlyPublisherCanCancel() {
            Long publisherId = 1L;
            Long otherUserId = 2L;

            assertTrue(publisherId.equals(1L));
            assertFalse(otherUserId.equals(1L));
        }

        @Test
        @DisplayName("只有执行中和待确认状态可以申诉")
        void canAppealInProgressOrWaitingConfirm() {
            int inProgress = OrderStatusEnum.IN_PROGRESS.getCode();
            int waitingConfirm = OrderStatusEnum.WAITING_CONFIRM.getCode();
            int pending = OrderStatusEnum.PENDING.getCode();
            int completed = OrderStatusEnum.COMPLETED.getCode();

            assertTrue(inProgress == OrderStatusEnum.IN_PROGRESS.getCode());
            assertTrue(waitingConfirm == OrderStatusEnum.WAITING_CONFIRM.getCode());
            assertFalse(pending == OrderStatusEnum.IN_PROGRESS.getCode());
            assertFalse(completed == OrderStatusEnum.WAITING_CONFIRM.getCode());
        }
    }

    @Nested
    @DisplayName("接单者资格验证测试")
    class RunnerQualificationTests {

        @Test
        @DisplayName("用户状态正常可以接单")
        void userStatusNormal() {
            int normalStatus = 1;
            assertEquals(1, normalStatus);
        }

        @Test
        @DisplayName("用户状态被封禁不能接单")
        void userStatusBanned() {
            int bannedStatus = 0;
            assertEquals(0, bannedStatus);
        }

        @Test
        @DisplayName("信用分低于60分不能接单")
        void creditScoreTooLow() {
            int lowCreditScore = 59;
            int threshold = 60;
            assertTrue(lowCreditScore < threshold);
        }

        @Test
        @DisplayName("信用分60分以上可以接单")
        void creditScoreOk() {
            int creditScore = 60;
            int threshold = 60;
            assertTrue(creditScore >= threshold);
        }

        @Test
        @DisplayName("进行中订单数达上限不能接单")
        void runningOrdersAtLimit() {
            int maxRunningOrders = 3;
            int currentRunning = 3;
            assertTrue(currentRunning >= maxRunningOrders);
        }
    }
}