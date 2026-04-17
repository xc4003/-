package com.example.demo.util;

import java.util.regex.Pattern;

/**
 * 手机号验证工具
 */
public class PhoneValidator {

    // 中国大陆手机号正则
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");

    /**
     * 验证手机号格式
     */
    public static boolean isValid(String phone) {
        if (phone == null || phone.length() != 11) {
            return false;
        }
        return PHONE_PATTERN.matcher(phone).matches();
    }
}