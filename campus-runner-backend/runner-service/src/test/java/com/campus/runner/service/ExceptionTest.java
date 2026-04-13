package com.campus.runner.service;

import com.campus.runner.common.exception.BusinessException;
import com.campus.runner.common.result.ResultCode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExceptionTest {

    @Test
    void testBusinessException() {
        BusinessException ex = new BusinessException("测试异常");
        
        assertEquals(500, ex.getCode());
        assertEquals("测试异常", ex.getMessage());
    }

    @Test
    void testBusinessExceptionWithCode() {
        BusinessException ex = new BusinessException(400, "参数错误");
        
        assertEquals(400, ex.getCode());
        assertEquals("参数错误", ex.getMessage());
    }

    @Test
    void testBusinessExceptionWithResultCode() {
        BusinessException ex = new BusinessException(ResultCode.VALIDATE_FAILED);
        
        assertEquals(400, ex.getCode());
        assertEquals("参数校验失败", ex.getMessage());
    }

    @Test
    void testResultCodeValues() {
        assertEquals(200, ResultCode.SUCCESS.getCode());
        assertEquals(500, ResultCode.FAILED.getCode());
        assertEquals(400, ResultCode.VALIDATE_FAILED.getCode());
        assertEquals(401, ResultCode.UNAUTHORIZED.getCode());
        assertEquals(403, ResultCode.FORBIDDEN.getCode());
        assertEquals(404, ResultCode.NOT_FOUND.getCode());
        assertEquals(429, ResultCode.TOO_MANY_REQUESTS.getCode());
    }

    @Test
    void testExceptionThrow() {
        assertThrows(BusinessException.class, () -> {
            throw new BusinessException("测试抛出异常");
        });
    }

    @Test
    void testExceptionChaining() {
        Exception cause = new RuntimeException("原始异常");
        BusinessException ex = new BusinessException("业务异常");
        ex.initCause(cause);
        
        assertEquals("业务异常", ex.getMessage());
        assertEquals(cause, ex.getCause());
    }

    @Test
    void testNullPointerException() {
        String nullStr = null;
        
        assertThrows(NullPointerException.class, () -> {
            nullStr.length();
        });
    }

    @Test
    void testIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> {
            Integer.parseInt("abc");
        });
    }

    @Test
    void testArithmeticException() {
        assertThrows(ArithmeticException.class, () -> {
            int result = 10 / 0;
        });
    }

    @Test
    void testIndexOutOfBoundsException() {
        int[] arr = {1, 2, 3};
        
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> {
            int val = arr[10];
        });
    }
}
