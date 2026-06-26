package com.campus.runner.common.sms;

public interface SmsService {

    void sendVerifyCode(String phone, String code, int expireMinutes);

    void sendNotification(String phone, String content);
}
