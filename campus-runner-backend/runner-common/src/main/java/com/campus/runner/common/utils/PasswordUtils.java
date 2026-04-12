package com.campus.runner.common.utils;

import cn.hutool.crypto.digest.BCrypt;
import cn.hutool.crypto.digest.DigestUtil;

public class PasswordUtils {

    public static String encode(String rawPassword) {
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt());
    }

    public static boolean matches(String rawPassword, String encodedPassword) {
        return BCrypt.checkpw(rawPassword, encodedPassword);
    }

    public static String md5(String input) {
        return DigestUtil.md5Hex(input);
    }

    public static String sha256(String input) {
        return DigestUtil.sha256Hex(input);
    }
}
