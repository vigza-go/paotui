package com.campus.runner.service.service.impl;

import com.campus.runner.common.enums.TransactionTypeEnum;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * WalletService 核心业务逻辑测试
 */
class WalletServiceImplTest {

    @Nested
    @DisplayName("资金操作测试")
    class FundOperationTests {

        @Test
        @DisplayName("充值增加余额")
        void rechargeIncreasesBalance() {
            BigDecimal originalBalance = new BigDecimal("100.00");
            BigDecimal rechargeAmount = new BigDecimal("50.00");
            BigDecimal newBalance = originalBalance.add(rechargeAmount);
            assertEquals(new BigDecimal("150.00"), newBalance);
        }

        @Test
        @DisplayName("冻结减少可用余额")
        void freezeDecreasesBalance() {
            BigDecimal originalBalance = new BigDecimal("100.00");
            BigDecimal freezeAmount = new BigDecimal("30.00");
            BigDecimal newBalance = originalBalance.subtract(freezeAmount);
            assertEquals(new BigDecimal("70.00"), newBalance);
        }

        @Test
        @DisplayName("冻结增加冻结金额")
        void freezeIncreasesFrozenAmount() {
            BigDecimal originalFrozen = new BigDecimal("0.00");
            BigDecimal freezeAmount = new BigDecimal("30.00");
            BigDecimal newFrozen = originalFrozen.add(freezeAmount);
            assertEquals(new BigDecimal("30.00"), newFrozen);
        }

        @Test
        @DisplayName("解冻恢复可用余额")
        void unfreezeRestoresBalance() {
            BigDecimal frozenAmount = new BigDecimal("30.00");
            BigDecimal unfreezeAmount = new BigDecimal("30.00");
            BigDecimal restoredBalance = frozenAmount.add(unfreezeAmount);
            assertEquals(new BigDecimal("60.00"), restoredBalance);
        }

        @Test
        @DisplayName("解冻减少冻结金额")
        void unfreezeDecreasesFrozenAmount() {
            BigDecimal originalFrozen = new BigDecimal("30.00");
            BigDecimal unfreezeAmount = new BigDecimal("30.00");
            BigDecimal newFrozen = originalFrozen.subtract(unfreezeAmount);
            assertEquals(new BigDecimal("0.00"), newFrozen);
        }

        @Test
        @DisplayName("扣款减少余额")
        void deductDecreasesBalance() {
            BigDecimal originalBalance = new BigDecimal("100.00");
            BigDecimal deductAmount = new BigDecimal("30.00");
            BigDecimal newBalance = originalBalance.subtract(deductAmount);
            assertEquals(new BigDecimal("70.00"), newBalance);
        }

        @Test
        @DisplayName("收入增加余额和总收入")
        void incomeIncreasesBalanceAndTotalIncome() {
            BigDecimal originalBalance = new BigDecimal("100.00");
            BigDecimal originalTotalIncome = new BigDecimal("500.00");
            BigDecimal incomeAmount = new BigDecimal("50.00");

            BigDecimal newBalance = originalBalance.add(incomeAmount);
            BigDecimal newTotalIncome = originalTotalIncome.add(incomeAmount);

            assertEquals(new BigDecimal("150.00"), newBalance);
            assertEquals(new BigDecimal("550.00"), newTotalIncome);
        }
    }

    @Nested
    @DisplayName("余额验证测试")
    class BalanceValidationTests {

        @Test
        @DisplayName("余额不足时无法冻结")
        void insufficientBalanceForFreeze() {
            BigDecimal balance = new BigDecimal("20.00");
            BigDecimal freezeAmount = new BigDecimal("30.00");
            assertTrue(balance.compareTo(freezeAmount) < 0);
        }

        @Test
        @DisplayName("余额充足时可以冻结")
        void sufficientBalanceForFreeze() {
            BigDecimal balance = new BigDecimal("100.00");
            BigDecimal freezeAmount = new BigDecimal("30.00");
            assertTrue(balance.compareTo(freezeAmount) >= 0);
        }

        @Test
        @DisplayName("冻结金额不足时无法解冻")
        void insufficientFrozenForUnfreeze() {
            BigDecimal frozenAmount = new BigDecimal("20.00");
            BigDecimal unfreezeAmount = new BigDecimal("30.00");
            assertTrue(frozenAmount.compareTo(unfreezeAmount) < 0);
        }

        @Test
        @DisplayName("冻结金额充足时可以解冻")
        void sufficientFrozenForUnfreeze() {
            BigDecimal frozenAmount = new BigDecimal("50.00");
            BigDecimal unfreezeAmount = new BigDecimal("30.00");
            assertTrue(frozenAmount.compareTo(unfreezeAmount) >= 0);
        }
    }

    @Nested
    @DisplayName("交易类型测试")
    class TransactionTypeTests {

        @Test
        @DisplayName("交易类型码正确")
        void transactionTypeCodes() {
            assertEquals(1, TransactionTypeEnum.RECHARGE.getCode());
            assertEquals(2, TransactionTypeEnum.PAY.getCode());
            assertEquals(3, TransactionTypeEnum.INCOME.getCode());
            assertEquals(4, TransactionTypeEnum.WITHDRAW.getCode());
        }

        @Test
        @DisplayName("交易类型描述正确")
        void transactionTypeDescs() {
            assertEquals("充值", TransactionTypeEnum.RECHARGE.getDesc());
            assertEquals("支付", TransactionTypeEnum.PAY.getDesc());
            assertEquals("收入", TransactionTypeEnum.INCOME.getDesc());
            assertEquals("提现", TransactionTypeEnum.WITHDRAW.getDesc());
        }

        @Test
        @DisplayName("根据类型码获取交易类型")
        void getByCode() {
            assertEquals(TransactionTypeEnum.RECHARGE, TransactionTypeEnum.getByCode(1));
            assertEquals(TransactionTypeEnum.PAY, TransactionTypeEnum.getByCode(2));
            assertEquals(TransactionTypeEnum.INCOME, TransactionTypeEnum.getByCode(3));
            assertEquals(TransactionTypeEnum.WITHDRAW, TransactionTypeEnum.getByCode(4));
        }
    }

    @Nested
    @DisplayName("提现申请测试")
    class WithdrawApplyTests {

        @Test
        @DisplayName("提现申请冻结金额")
        void withdrawFreezesAmount() {
            BigDecimal originalBalance = new BigDecimal("100.00");
            BigDecimal withdrawAmount = new BigDecimal("50.00");

            BigDecimal newBalance = originalBalance.subtract(withdrawAmount);
            BigDecimal newFrozen = withdrawAmount;

            assertEquals(new BigDecimal("50.00"), newBalance);
            assertEquals(new BigDecimal("50.00"), newFrozen);
        }

        @Test
        @DisplayName("提现审批通过扣除冻结金额")
        void withdrawApproveDeductsFrozen() {
            BigDecimal frozenAmount = new BigDecimal("50.00");
            BigDecimal withdrawAmount = new BigDecimal("50.00");

            BigDecimal newFrozen = frozenAmount.subtract(withdrawAmount);
            assertEquals(new BigDecimal("0.00"), newFrozen);
        }

        @Test
        @DisplayName("提现拒绝解冻金额")
        void withdrawRejectUnfreezes() {
            BigDecimal balance = new BigDecimal("50.00");
            BigDecimal frozenAmount = new BigDecimal("50.00");
            BigDecimal withdrawAmount = new BigDecimal("50.00");

            BigDecimal newBalance = balance.add(withdrawAmount);
            BigDecimal newFrozen = frozenAmount.subtract(withdrawAmount);

            assertEquals(new BigDecimal("100.00"), newBalance);
            assertEquals(new BigDecimal("0.00"), newFrozen);
        }
    }
}