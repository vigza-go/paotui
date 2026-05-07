package com.campus.runner.common.utils;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;

public class SnowflakeIdGenerator {
    
    private static final Snowflake SNOWFLAKE = IdUtil.getSnowflake(1, 1);

    public static Long nextId() {
        return SNOWFLAKE.nextId();
    }

    public static String nextIdStr() {
        return String.valueOf(nextId());
    }

    public static String generateOrderNo(String prefix) {
        return prefix + IdUtil.getSnowflake(1, 1).nextIdStr();
    }
}
