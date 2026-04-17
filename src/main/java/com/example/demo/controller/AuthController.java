package com.example.demo.controller;

import com.example.demo.dto.*;
import com.example.demo.service.AuthService;
import com.example.demo.service.impl.AuthServiceImpl;
import com.example.demo.vo.LoginVO;
import com.example.demo.vo.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final AuthServiceImpl authServiceImpl;

    /**
     * 登录
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@Validated @RequestBody LoginDTO dto) {
        return authService.login(dto);
    }

    /**
     * 注册
     */
    @PostMapping("/register")
    public Result<Void> register(@Validated @RequestBody RegisterDTO dto) {
        return authService.register(dto);
    }

    /**
     * 发送验证码
     */
    @PostMapping("/sms-code")
    public Result<Void> sendSmsCode(@Validated @RequestBody SmsCodeDTO dto) {
        return authServiceImpl.sendSmsCode(dto.getPhone(), dto.getType());
    }

    /**
     * 验证验证码
     */
    @PostMapping("/verify-code")
    public Result<Void> verifyCode(@Validated @RequestBody VerifyCodeDTO dto) {
        Integer type = dto.getType().equals("register") ? 1 : 2;
        return authService.verifyCode(dto.getPhone(), dto.getCode(), type);
    }

    /**
     * 重置密码
     */
    @PostMapping("/reset-password")
    public Result<Void> resetPassword(@Validated @RequestBody ResetPasswordDTO dto) {
        return authService.resetPassword(dto);
    }

    /**
     * 检查手机号是否已注册
     */
    @GetMapping("/check-phone")
    public Result<Boolean> checkPhone(@RequestParam String phone) {
        return authService.checkPhone(phone);
    }
}