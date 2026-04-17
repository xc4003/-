package com.example.demo.service.impl;

import com.example.demo.service.SmsService;
import com.example.demo.vo.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 短信服务实现 (模拟发送)
 * 生产环境需接入真实短信服务商如阿里云、腾讯云等
 */
@Slf4j
@Service
public class SmsServiceImpl implements SmsService {

    @Override
    public Result<Void> sendCode(String phone, String code, String type) {
        // 模拟发送短信
        // 生产环境应调用短信服务商API
        log.info("【模拟短信】发送验证码到手机 {}: 验证码={}, 类型={}", phone, code, type);

        // TODO: 接入真实短信服务
        // 示例: 阿里云短信
        // SendSmsRequest request = new SendSmsRequest();
        // request.setPhoneNumbers(phone);
        // request.setSignName("您的签名");
        // request.setTemplateCode("SMS_123456789");
        // request.setTemplateParam("{\"code\":\"" + code + "\"}");
        // client.sendSms(request);

        return Result.success();
    }
}