package com.campus.runner.service;

import com.campus.runner.common.utils.PasswordUtils;
import com.campus.runner.common.utils.SnowflakeIdGenerator;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class UtilsTest {

    @Test
    void testPasswordEncode() {
        String rawPassword = "123456";
        String encoded = PasswordUtils.encode(rawPassword);
        
        assertNotNull(encoded);
        assertNotEquals(rawPassword, encoded);
        assertTrue(encoded.startsWith("$2a$"));
    }

    @Test
    void testPasswordMatches() {
        String rawPassword = "123456";
        String encoded = PasswordUtils.encode(rawPassword);
        
        assertTrue(PasswordUtils.matches(rawPassword, encoded));
        assertFalse(PasswordUtils.matches("wrong_password", encoded));
    }

    @Test
    void testPasswordUniqueness() {
        String password = "123456";
        String encoded1 = PasswordUtils.encode(password);
        String encoded2 = PasswordUtils.encode(password);
        
        assertNotEquals(encoded1, encoded2);
    }

    @Test
    void testMd5() {
        String input = "hello";
        String md5 = PasswordUtils.md5(input);
        
        assertNotNull(md5);
        assertEquals(32, md5.length());
        assertTrue(md5.matches("[a-f0-9]{32}"));
    }

    @Test
    void testMd5Consistency() {
        String input = "test123";
        String md5_1 = PasswordUtils.md5(input);
        String md5_2 = PasswordUtils.md5(input);
        
        assertEquals(md5_1, md5_2);
    }

    @Test
    void testSha256() {
        String input = "hello";
        String sha256 = PasswordUtils.sha256(input);
        
        assertNotNull(sha256);
        assertEquals(64, sha256.length());
        assertTrue(sha256.matches("[a-f0-9]{64}"));
    }

    @Test
    void testSnowflakeIdGenerator() {
        Long id1 = SnowflakeIdGenerator.nextId();
        Long id2 = SnowflakeIdGenerator.nextId();
        
        assertNotNull(id1);
        assertNotNull(id2);
        assertTrue(id1 > 0);
        assertTrue(id2 > 0);
        assertNotEquals(id1, id2);
    }

    @Test
    void testSnowflakeIdString() {
        String id = SnowflakeIdGenerator.nextIdStr();
        
        assertNotNull(id);
        assertTrue(id.matches("\\d+"));
    }

    @Test
    void testSnowflakeIdUniqueness() {
        Set<Long> ids = new HashSet<>();
        int count = 10000;
        
        for (int i = 0; i < count; i++) {
            ids.add(SnowflakeIdGenerator.nextId());
        }
        
        assertEquals(count, ids.size());
    }

    @Test
    void testOrderNoGeneration() {
        String orderNo = SnowflakeIdGenerator.generateOrderNo("TO");
        
        assertNotNull(orderNo);
        assertTrue(orderNo.startsWith("TO"));
        assertTrue(orderNo.length() > 2);
    }

    @Test
    void testOrderNoUniqueness() {
        Set<String> orderNos = new HashSet<>();
        int count = 1000;
        
        for (int i = 0; i < count; i++) {
            orderNos.add(SnowflakeIdGenerator.generateOrderNo("TO"));
        }
        
        assertEquals(count, orderNos.size());
    }
}
