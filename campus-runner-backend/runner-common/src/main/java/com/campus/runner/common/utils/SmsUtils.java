package com.campus.runner.common.utils;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import com.campus.runner.common.constant.RedisConstant;
import com.campus.runner.common.exception.BusinessException;

import java.util.concurrent.TimeUnit;

@Component
public class SmsUtils {

    @Autowired
    private StringRedisTemplate redisTemplate;

    public void sendCode(String phone) {
        String code = RandomUtil.randomNumbers(6);
        String key = RedisConstant.SMS_CODE + phone;
        
        String existCode = redisTemplate.opsForValue().get(key);
        if (StrUtil.isNotBlank(existCode)) {
            Long expire = redisTemplate.getExpire(key, TimeUnit.SECONDS);
            if (expire != null && expire > RedisConstant.SMS_CODE_EXPIRE - 60) {
                throw new BusinessException("验证码发送过于频繁，请稍后再试");
            }
        }
        
        redisTemplate.opsForValue().set(key, code, RedisConstant.SMS_CODE_EXPIRE, TimeUnit.SECONDS);
        
        System.out.println("发送短信验证码到手机: " + phone + ", 验证码: " + code);
    }

    public boolean verifyCode(String phone, String code) {
        if (StrUtil.isBlank(phone) || StrUtil.isBlank(code)) {
            return false;
        }
        String key = RedisConstant.SMS_CODE + phone;
        String savedCode = redisTemplate.opsForValue().get(key);
        if (code.equals(savedCode)) {
            redisTemplate.delete(key);
            return true;
        }
        return false;
    }
}
