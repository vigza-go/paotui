package com.campus.runner.common.utils;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.campus.runner.common.sms.AliyunSmsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import com.campus.runner.common.constant.RedisConstant;
import com.campus.runner.common.exception.BusinessException;
import com.campus.runner.common.sms.SmsService;

import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class SmsUtils {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private AliyunSmsService smsService;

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

        int expireMinutes = (int) TimeUnit.SECONDS.toMinutes(RedisConstant.SMS_CODE_EXPIRE);
        smsService.sendVerifyCode(phone, code, expireMinutes);
        log.info("短信验证码已发送, 手机号: {}, 验证码: {}", phone, code);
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
