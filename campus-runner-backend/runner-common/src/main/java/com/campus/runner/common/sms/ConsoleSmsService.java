package com.campus.runner.common.sms;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@Primary
public class ConsoleSmsService implements SmsService {

    @Override
    public void sendVerifyCode(String phone, String code, int expireMinutes) {
        log.info("========================================");
        log.info("【短信验证码】手机号: {}", phone);
        log.info("【短信验证码】验证码: {}", code);
        log.info("【短信验证码】有效期: {}分钟", expireMinutes);
        log.info("========================================");
    }

    @Override
    public void sendNotification(String phone, String content) {
        log.info("【短信通知】手机号: {}, 内容: {}", phone, content);
    }
}
