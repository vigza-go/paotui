package com.campus.runner.service;

import com.campus.runner.common.enums.AuthStatusEnum;
import com.campus.runner.common.enums.OrderStatusEnum;
import com.campus.runner.common.enums.TransactionTypeEnum;
import com.campus.runner.common.enums.UserTypeEnum;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnumTest {

    @Test
    void testUserTypeEnum() {
        assertEquals(1, UserTypeEnum.STUDENT.getCode());
        assertEquals(2, UserTypeEnum.TEACHER.getCode());
        assertEquals("学生", UserTypeEnum.STUDENT.getDesc());
        assertEquals("教职工", UserTypeEnum.TEACHER.getDesc());
    }

    @Test
    void testUserTypeEnumGetByCode() {
        assertEquals(UserTypeEnum.STUDENT, UserTypeEnum.getByCode(1));
        assertEquals(UserTypeEnum.TEACHER, UserTypeEnum.getByCode(2));
        assertNull(UserTypeEnum.getByCode(999));
    }

    @Test
    void testAuthStatusEnum() {
        assertEquals(0, AuthStatusEnum.NOT_AUTH.getCode());
        assertEquals(1, AuthStatusEnum.AUTHING.getCode());
        assertEquals(2, AuthStatusEnum.AUTHED.getCode());
        assertEquals(3, AuthStatusEnum.AUTH_FAILED.getCode());
    }

    @Test
    void testOrderStatusEnum() {
        assertEquals(0, OrderStatusEnum.PENDING.getCode());
        assertEquals(1, OrderStatusEnum.ACCEPTED.getCode());
        assertEquals(2, OrderStatusEnum.IN_PROGRESS.getCode());
        assertEquals(3, OrderStatusEnum.WAITING_CONFIRM.getCode());
        assertEquals(4, OrderStatusEnum.COMPLETED.getCode());
        assertEquals(5, OrderStatusEnum.CANCELLED.getCode());
        assertEquals(6, OrderStatusEnum.APPEALING.getCode());
    }

    @Test
    void testOrderStatusEnumGetByCode() {
        assertEquals(OrderStatusEnum.PENDING, OrderStatusEnum.getByCode(0));
        assertEquals(OrderStatusEnum.COMPLETED, OrderStatusEnum.getByCode(4));
        assertNull(OrderStatusEnum.getByCode(999));
    }

    @Test
    void testOrderStatusEnumDesc() {
        assertEquals("待接单", OrderStatusEnum.PENDING.getDesc());
        assertEquals("已接单", OrderStatusEnum.ACCEPTED.getDesc());
        assertEquals("执行中", OrderStatusEnum.IN_PROGRESS.getDesc());
        assertEquals("待确认", OrderStatusEnum.WAITING_CONFIRM.getDesc());
        assertEquals("已完成", OrderStatusEnum.COMPLETED.getDesc());
        assertEquals("已取消", OrderStatusEnum.CANCELLED.getDesc());
        assertEquals("申诉中", OrderStatusEnum.APPEALING.getDesc());
    }

    @Test
    void testTransactionTypeEnum() {
        assertEquals(1, TransactionTypeEnum.RECHARGE.getCode());
        assertEquals(2, TransactionTypeEnum.PAY.getCode());
        assertEquals(3, TransactionTypeEnum.INCOME.getCode());
        assertEquals(4, TransactionTypeEnum.WITHDRAW.getCode());
        assertEquals(5, TransactionTypeEnum.REFUND.getCode());
    }

    @Test
    void testTransactionTypeEnumDesc() {
        assertEquals("充值", TransactionTypeEnum.RECHARGE.getDesc());
        assertEquals("支付", TransactionTypeEnum.PAY.getDesc());
        assertEquals("收入", TransactionTypeEnum.INCOME.getDesc());
        assertEquals("提现", TransactionTypeEnum.WITHDRAW.getDesc());
        assertEquals("退款", TransactionTypeEnum.REFUND.getDesc());
    }

    @Test
    void testEnumValues() {
        UserTypeEnum[] types = UserTypeEnum.values();
        assertEquals(2, types.length);
        
        OrderStatusEnum[] statuses = OrderStatusEnum.values();
        assertEquals(7, statuses.length);
    }

    @Test
    void testEnumValueOf() {
        UserTypeEnum type = UserTypeEnum.valueOf("STUDENT");
        assertEquals(UserTypeEnum.STUDENT, type);
        
        OrderStatusEnum status = OrderStatusEnum.valueOf("PENDING");
        assertEquals(OrderStatusEnum.PENDING, status);
    }

    @Test
    void testEnumOrdinal() {
        assertEquals(0, UserTypeEnum.STUDENT.ordinal());
        assertEquals(1, UserTypeEnum.TEACHER.ordinal());
        
        assertEquals(0, OrderStatusEnum.PENDING.ordinal());
        assertEquals(1, OrderStatusEnum.ACCEPTED.ordinal());
    }
}
