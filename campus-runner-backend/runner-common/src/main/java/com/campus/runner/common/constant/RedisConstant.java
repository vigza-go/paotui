package com.campus.runner.common.constant;

public interface RedisConstant {
    String PREFIX = "campus:runner:";
    
    String USER_TOKEN = PREFIX + "user:token:";
    String USER_INFO = PREFIX + "user:info:";
    String SMS_CODE = PREFIX + "sms:code:";
    String CAPTCHA_CODE = PREFIX + "captcha:";
    
    String TASK_LIST = PREFIX + "task:list:";
    String TASK_DETAIL = PREFIX + "task:detail:";
    
    String LOCK_ORDER_ACCEPT = PREFIX + "lock:order:accept:";
    String LOCK_WALLET = PREFIX + "lock:wallet:";
    
    String WECHAT_ACCESS_TOKEN = PREFIX + "wechat:access:token";
    
    long TOKEN_EXPIRE = 7 * 24 * 60 * 60;
    long SMS_CODE_EXPIRE = 5 * 60;
    long CAPTCHA_EXPIRE = 5 * 60;
}
