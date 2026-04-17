package com.example.demo.service;

import com.example.demo.dto.*;
import com.example.demo.vo.LoginVO;
import com.example.demo.vo.Result;

/**
 * 认证服务接口
 */
public interface AuthService {

    /**
     * 登录
     */
    Result<LoginVO> login(LoginDTO dto);

    /**
     * 注册
     */
    Result<Void> register(RegisterDTO dto);

    /**
     * 重置密码
     */
    Result<Void> resetPassword(ResetPasswordDTO dto);

    /**
     * 检查手机号是否已注册
     */
    Result<Boolean> checkPhone(String phone);

    /**
     * 验证验证码
     */
    Result<Void> verifyCode(String phone, String code, Integer type);
}