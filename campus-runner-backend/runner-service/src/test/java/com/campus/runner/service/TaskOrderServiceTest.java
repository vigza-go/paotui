package com.campus.runner.service;

import com.campus.runner.common.enums.OrderStatusEnum;
import com.campus.runner.service.entity.TaskOrder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class TaskOrderServiceTest {

    private TaskOrder testOrder;

    @BeforeEach
    void setUp() {
        testOrder = new TaskOrder();
        testOrder.setId(1L);
        testOrder.setOrderNo("TO20260413001");
        testOrder.setCategoryId(1L);
        testOrder.setPublisherId(1L);
        testOrder.setRunnerId(2L);
        testOrder.setTitle("代取快递测试");
        testOrder.setPickupAddress("菜鸟驿站");
        testOrder.setPickupPhone("13800138001");
        testOrder.setDeliveryAddress("宿舍楼1栋");
        testOrder.setDeliveryPhone("13800138002");
        testOrder.setReward(new BigDecimal("10.00"));
        testOrder.setPlatformFee(new BigDecimal("0.50"));
        testOrder.setActualAmount(new BigDecimal("9.50"));
        testOrder.setStatus(OrderStatusEnum.PENDING.getCode());
        testOrder.setCreateTime(LocalDateTime.now());
    }

    @Test
    void testOrderEntity() {
        assertNotNull(testOrder);
        assertEquals("TO20260413001", testOrder.getOrderNo());
        assertEquals("代取快递测试", testOrder.getTitle());
    }

    @Test
    void testOrderStatus() {
        assertEquals(OrderStatusEnum.PENDING.getCode(), testOrder.getStatus());
        
        testOrder.setStatus(OrderStatusEnum.ACCEPTED.getCode());
        assertEquals(OrderStatusEnum.ACCEPTED.getCode(), testOrder.getStatus());
    }

    @Test
    void testOrderAmount() {
        assertEquals(new BigDecimal("10.00"), testOrder.getReward());
        assertEquals(new BigDecimal("0.50"), testOrder.getPlatformFee());
        assertEquals(new BigDecimal("9.50"), testOrder.getActualAmount());
    }

    @Test
    void testOrderStatusEnum() {
        assertEquals(0, OrderStatusEnum.PENDING.getCode());
        assertEquals(1, OrderStatusEnum.ACCEPTED.getCode());
        assertEquals(2, OrderStatusEnum.IN_PROGRESS.getCode());
        assertEquals(3, OrderStatusEnum.WAITING_CONFIRM.getCode());
        assertEquals(4, OrderStatusEnum.COMPLETED.getCode());
        assertEquals(5, OrderStatusEnum.CANCELLED.getCode());
    }
}
