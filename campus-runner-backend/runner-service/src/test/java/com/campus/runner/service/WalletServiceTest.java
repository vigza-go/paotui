package com.campus.runner.service;

import com.campus.runner.service.entity.Wallet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class WalletServiceTest {

    private Wallet testWallet;

    @BeforeEach
    void setUp() {
        testWallet = new Wallet();
        testWallet.setId(1L);
        testWallet.setUserId(1L);
        testWallet.setBalance(new BigDecimal("100.00"));
        testWallet.setFrozenAmount(BigDecimal.ZERO);
        testWallet.setTotalIncome(new BigDecimal("500.00"));
        testWallet.setTotalWithdraw(new BigDecimal("200.00"));
        testWallet.setVersion(0);
    }

    @Test
    void testWalletEntity() {
        assertNotNull(testWallet);
        assertEquals(new BigDecimal("100.00"), testWallet.getBalance());
        assertEquals(new BigDecimal("500.00"), testWallet.getTotalIncome());
    }

    @Test
    void testWalletBalanceCalculation() {
        BigDecimal income = new BigDecimal("50.00");
        BigDecimal newBalance = testWallet.getBalance().add(income);
        testWallet.setBalance(newBalance);
        
        assertEquals(new BigDecimal("150.00"), testWallet.getBalance());
    }

    @Test
    void testWalletFreeze() {
        BigDecimal freezeAmount = new BigDecimal("30.00");
        assertTrue(testWallet.getBalance().compareTo(freezeAmount) >= 0);
        
        testWallet.setBalance(testWallet.getBalance().subtract(freezeAmount));
        testWallet.setFrozenAmount(testWallet.getFrozenAmount().add(freezeAmount));
        
        assertEquals(new BigDecimal("70.00"), testWallet.getBalance());
        assertEquals(new BigDecimal("30.00"), testWallet.getFrozenAmount());
    }

    @Test
    void testWalletInsufficientBalance() {
        BigDecimal withdrawAmount = new BigDecimal("200.00");
        assertFalse(testWallet.getBalance().compareTo(withdrawAmount) >= 0);
    }
}
