package com.example.demo.util;

import cn.hutool.core.util.RandomUtil;

/**
 * 验证码生成工具
 */
public class CodeUtil {

    /**
     * 生成6位数字验证码
     */
    public static String generateCode() {
        return RandomUtil.randomNumbers(6);
    }
}