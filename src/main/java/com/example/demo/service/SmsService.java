package com.example.demo.service;

import com.example.demo.vo.Result;

/**
 * 短信服务接口
 */
public interface SmsService {

    /**
     * 发送验证码
     * @param phone 手机号
     * @param code 验证码
     * @param type 类型 (register/reset)
     */
    Result<Void> sendCode(String phone, String code, String type);
}