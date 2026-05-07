package com.campus.runner.service;

import com.campus.runner.service.dto.LoginDTO;
import com.campus.runner.service.dto.RegisterDTO;
import com.campus.runner.service.dto.TaskCreateDTO;
import com.campus.runner.service.dto.WithdrawApplyDTO;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class DtoTest {

    @Test
    void testLoginDTO() {
        LoginDTO dto = new LoginDTO();
        dto.setPhone("13800138000");
        dto.setPassword("123456");
        dto.setLoginType("password");
        
        assertEquals("13800138000", dto.getPhone());
        assertEquals("123456", dto.getPassword());
        assertEquals("password", dto.getLoginType());
    }

    @Test
    void testRegisterDTO() {
        RegisterDTO dto = new RegisterDTO();
        dto.setPhone("13800138000");
        dto.setPassword("123456");
        dto.setCode("123456");
        dto.setUserNo("2024001");
        dto.setRealName("张三");
        dto.setUserType(1);
        
        assertEquals("13800138000", dto.getPhone());
        assertEquals("123456", dto.getPassword());
        assertEquals("2024001", dto.getUserNo());
        assertEquals("张三", dto.getRealName());
        assertEquals(1, dto.getUserType());
    }

    @Test
    void testTaskCreateDTO() {
        TaskCreateDTO dto = new TaskCreateDTO();
        dto.setCategoryId(1L);
        dto.setTitle("代取快递");
        dto.setPickupAddress("菜鸟驿站");
        dto.setPickupPhone("13800138001");
        dto.setDeliveryAddress("宿舍楼");
        dto.setDeliveryPhone("13800138002");
        dto.setReward(new BigDecimal("10.00"));
        
        assertEquals(1L, dto.getCategoryId());
        assertEquals("代取快递", dto.getTitle());
        assertEquals(new BigDecimal("10.00"), dto.getReward());
    }

    @Test
    void testWithdrawApplyDTO() {
        WithdrawApplyDTO dto = new WithdrawApplyDTO();
        dto.setAmount(new BigDecimal("100.00"));
        dto.setRealName("张三");
        dto.setAccountType(1);
        dto.setAccountNo("wx123456");
        
        assertEquals(new BigDecimal("100.00"), dto.getAmount());
        assertEquals("张三", dto.getRealName());
        assertEquals(1, dto.getAccountType());
        assertEquals("wx123456", dto.getAccountNo());
    }

    @Test
    void testDTOToString() {
        LoginDTO dto = new LoginDTO();
        dto.setPhone("13800138000");
        
        String str = dto.toString();
        assertNotNull(str);
        assertTrue(str.contains("LoginDTO"));
    }

    @Test
    void testDTOEquals() {
        LoginDTO dto1 = new LoginDTO();
        dto1.setPhone("13800138000");
        
        LoginDTO dto2 = new LoginDTO();
        dto2.setPhone("13800138000");
        
        LoginDTO dto3 = new LoginDTO();
        dto3.setPhone("13900139000");
        
        assertEquals(dto1, dto2);
        assertNotEquals(dto1, dto3);
    }

    @Test
    void testDTOHashCode() {
        LoginDTO dto1 = new LoginDTO();
        dto1.setPhone("13800138000");
        
        LoginDTO dto2 = new LoginDTO();
        dto2.setPhone("13800138000");
        
        assertEquals(dto1.hashCode(), dto2.hashCode());
    }

    @Test
    void testNullFields() {
        LoginDTO dto = new LoginDTO();
        
        assertNull(dto.getPhone());
        assertNull(dto.getPassword());
        assertNull(dto.getLoginType());
    }

    @Test
    void testBigDecimalInDTO() {
        TaskCreateDTO dto = new TaskCreateDTO();
        BigDecimal reward = new BigDecimal("99.99");
        dto.setReward(reward);
        
        assertEquals(0, reward.compareTo(dto.getReward()));
    }
}
