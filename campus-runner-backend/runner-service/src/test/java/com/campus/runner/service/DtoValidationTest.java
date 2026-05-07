package com.campus.runner.service;

import com.campus.runner.service.dto.*;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DtoValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void testLoginDTOValidation() {
        LoginDTO dto = new LoginDTO();
        dto.setLoginType("password");
        
        Set<ConstraintViolation<LoginDTO>> violations = validator.validate(dto);
        
        dto.setPhone("13800138000");
        dto.setPassword("123456");
        violations = validator.validate(dto);
        assertTrue(violations.isEmpty());
        
        dto.setPhone("12345");
        violations = validator.validate(dto);
        assertFalse(violations.isEmpty());
        
        dto.setPhone("13800138000");
        dto.setPassword("123");
        violations = validator.validate(dto);
        assertFalse(violations.isEmpty());
    }

    @Test
    void testRegisterDTOValidation() {
        RegisterDTO dto = new RegisterDTO();
        
        Set<ConstraintViolation<RegisterDTO>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty());
        
        dto.setPhone("13800138000");
        dto.setPassword("123456");
        dto.setCode("1234");
        dto.setUserNo("2020001");
        dto.setRealName("测试用户");
        
        violations = validator.validate(dto);
        assertTrue(violations.isEmpty());
    }

    @Test
    void testAddressDTOValidation() {
        AddressDTO dto = new AddressDTO();
        
        Set<ConstraintViolation<AddressDTO>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty());
        
        dto.setName("张三");
        dto.setPhone("13800138000");
        dto.setAddress("北京市海淀区清华大学");
        
        violations = validator.validate(dto);
        assertTrue(violations.isEmpty());
        
        dto.setPhone("12345");
        violations = validator.validate(dto);
        assertFalse(violations.isEmpty());
    }

    @Test
    void testTaskCreateDTOValidation() {
        TaskCreateDTO dto = new TaskCreateDTO();
        
        Set<ConstraintViolation<TaskCreateDTO>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty());
        
        dto.setCategoryId(1L);
        dto.setTitle("代取快递任务");
        dto.setPickupPhone("13800138000");
        dto.setPickupAddress("北京市海淀区快递点");
        dto.setDeliveryPhone("13800138001");
        dto.setDeliveryAddress("北京市海淀区宿舍楼");
        dto.setReward(new BigDecimal("10.00"));
        
        violations = validator.validate(dto);
        assertTrue(violations.isEmpty());
        
        dto.setReward(new BigDecimal("0.50"));
        violations = validator.validate(dto);
        assertFalse(violations.isEmpty());
        
        dto.setReward(new BigDecimal("10000.00"));
        violations = validator.validate(dto);
        assertFalse(violations.isEmpty());
    }

    @Test
    void testWithdrawApplyDTOValidation() {
        WithdrawApplyDTO dto = new WithdrawApplyDTO();
        
        Set<ConstraintViolation<WithdrawApplyDTO>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty());
        
        dto.setAmount(new BigDecimal("100.00"));
        dto.setRealName("张三");
        dto.setAccountType(1);
        dto.setAccountNo("wx123456");
        
        violations = validator.validate(dto);
        assertTrue(violations.isEmpty());
        
        dto.setAmount(new BigDecimal("0.50"));
        violations = validator.validate(dto);
        assertFalse(violations.isEmpty());
        
        dto.setAmount(new BigDecimal("6000.00"));
        violations = validator.validate(dto);
        assertFalse(violations.isEmpty());
    }

    @Test
    void testEvaluationDTOValidation() {
        EvaluationDTO dto = new EvaluationDTO();
        
        Set<ConstraintViolation<EvaluationDTO>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty());
        
        dto.setOrderId(1L);
        dto.setEvaluatedId(2L);
        dto.setScore(5);
        
        violations = validator.validate(dto);
        assertTrue(violations.isEmpty());
        
        dto.setScore(0);
        violations = validator.validate(dto);
        assertFalse(violations.isEmpty());
        
        dto.setScore(6);
        violations = validator.validate(dto);
        assertFalse(violations.isEmpty());
    }
}
