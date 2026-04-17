package com.example.demo.service.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.dao.UserMapper;
import com.example.demo.dao.VerificationCodeMapper;
import com.example.demo.dto.*;
import com.example.demo.po.User;
import com.example.demo.po.VerificationCode;
import com.example.demo.service.AuthService;
import com.example.demo.service.SmsService;
import com.example.demo.util.CodeUtil;
import com.example.demo.util.JwtUtil;
import com.example.demo.util.PasswordUtil;
import com.example.demo.util.PhoneValidator;
import com.example.demo.vo.LoginVO;
import com.example.demo.vo.Result;
import com.example.demo.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

/**
 * 认证服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final VerificationCodeMapper codeMapper;
    private final SmsService smsService;
    private final StringRedisTemplate redisTemplate;

    // Redis key 前缀
    private static final String LOGIN_FAIL_PREFIX = "login:fail:";
    private static final String SMS_SEND_PREFIX = "sms:send:";
    private static final String SMS_DAILY_PREFIX = "sms:daily:";

    // 最大登录失败次数
    private static final int MAX_LOGIN_FAIL = 5;
    // 登录失败锁定时间(分钟)
    private static final int LOCK_TIME = 15;
    // 验证码发送间隔(秒)
    private static final int SMS_INTERVAL = 60;
    // 每日验证码上限
    private static final int SMS_DAILY_LIMIT = 5;

    @Override
    public Result<LoginVO> login(LoginDTO dto) {
        String phone = dto.getPhone();
        String password = dto.getPassword();

        // 检查是否被锁定
        String lockKey = LOGIN_FAIL_PREFIX + phone;
        String lockValue = redisTemplate.opsForValue().get(lockKey);
        if (lockValue != null && Integer.parseInt(lockValue) >= MAX_LOGIN_FAIL) {
            long remaining = redisTemplate.getExpire(lockKey, TimeUnit.MINUTES);
            return Result.fail("账户已锁定，请" + remaining + "分钟后重试");
        }

        // 查询用户
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getPhone, phone)
        );

        // 用户不存在
        if (user == null) {
            return Result.fail("该手机号未注册，请先注册");
        }

        // 用户被禁用
        if (user.getStatus() == 0) {
            return Result.fail("账户已被禁用，请联系客服");
        }

        // 验证密码
        if (!PasswordUtil.matches(password, user.getPassword())) {
            // 记录失败次数
            Long failCount = redisTemplate.opsForValue().increment(lockKey);
            redisTemplate.expire(lockKey, LOCK_TIME, TimeUnit.MINUTES);
            return Result.fail("密码错误，已失败" + failCount + "次，超过5次将锁定账户");
        }

        // 登录成功，清除失败记录
        redisTemplate.delete(lockKey);

        // 生成Token
        String token = JwtUtil.generateToken(user.getId(), user.getPhone());

        UserVO userVO = new UserVO(user.getId(), user.getPhone(), user.getNickname());
        LoginVO loginVO = new LoginVO(token, userVO);

        return Result.success("登录成功", loginVO);
    }

    @Override
    @Transactional
    public Result<Void> register(RegisterDTO dto) {
        String phone = dto.getPhone();
        String code = dto.getCode();
        String password = dto.getPassword();

        // 检查手机号是否已注册
        User existUser = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getPhone, phone)
        );
        if (existUser != null) {
            return Result.fail("该手机号已注册，请直接登录");
        }

        // 验证验证码
        Result<Void> verifyResult = verifyCode(phone, code, 1);
        if (!verifyResult.getSuccess()) {
            return verifyResult;
        }

        // 创建用户
        User user = new User();
        user.setPhone(phone);
        user.setPassword(PasswordUtil.encode(password));
        user.setStatus(1);
        userMapper.insert(user);

        return Result.success("注册成功");
    }

    @Override
    @Transactional
    public Result<Void> resetPassword(ResetPasswordDTO dto) {
        String phone = dto.getPhone();
        String code = dto.getCode();
        String newPassword = dto.getNewPassword();

        // 检查用户是否存在
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getPhone, phone)
        );
        if (user == null) {
            return Result.fail("该手机号未注册");
        }

        // 验证验证码
        Result<Void> verifyResult = verifyCode(phone, code, 2);
        if (!verifyResult.getSuccess()) {
            return verifyResult;
        }

        // 检查新密码是否与原密码相同
        if (PasswordUtil.matches(newPassword, user.getPassword())) {
            return Result.fail("新密码不能与原密码相同");
        }

        // 更新密码
        user.setPassword(PasswordUtil.encode(newPassword));
        userMapper.updateById(user);

        return Result.success("密码重置成功");
    }

    @Override
    public Result<Boolean> checkPhone(String phone) {
        if (!PhoneValidator.isValid(phone)) {
            return Result.fail("手机号格式不正确");
        }

        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getPhone, phone)
        );

        return Result.success(user != null);
    }

    @Override
    public Result<Void> verifyCode(String phone, String code, Integer type) {
        VerificationCode validCode = codeMapper.findLatestValid(phone, type, LocalDateTime.now());

        if (validCode == null) {
            return Result.fail("验证码已过期或不存在，请重新获取");
        }

        if (!validCode.getCode().equals(code)) {
            return Result.fail("验证码错误");
        }

        // 标记已使用
        validCode.setUsed(true);
        codeMapper.updateById(validCode);

        return Result.success();
    }

    /**
     * 发送验证码 (供SmsService调用)
     */
    public Result<Void> sendSmsCode(String phone, String type) {
        // 类型转换
        Integer codeType = type.equals("register") ? 1 : 2;

        // 注册类型：检查手机号是否已注册
        if (codeType == 1) {
            User existUser = userMapper.selectOne(
                    new LambdaQueryWrapper<User>().eq(User::getPhone, phone)
            );
            if (existUser != null) {
                return Result.fail("该手机号已注册，请直接登录");
            }
        }

        // 找回密码类型：检查手机号是否已注册
        if (codeType == 2) {
            User existUser = userMapper.selectOne(
                    new LambdaQueryWrapper<User>().eq(User::getPhone, phone)
            );
            if (existUser == null) {
                return Result.fail("该手机号未注册");
            }
        }

        // 检查发送频率
        String intervalKey = SMS_SEND_PREFIX + phone;
        String lastSendTime = redisTemplate.opsForValue().get(intervalKey);
        if (lastSendTime != null) {
            long remaining = SMS_INTERVAL - (System.currentTimeMillis() - Long.parseLong(lastSendTime)) / 1000;
            if (remaining > 0) {
                return Result.fail("请在" + remaining + "秒后重试");
            }
        }

        // 检查每日发送次数
        String dailyKey = SMS_DAILY_PREFIX + phone + ":" + DateUtil.today();
        Long dailyCount = redisTemplate.opsForValue().increment(dailyKey);
        if (dailyCount != null && dailyCount > SMS_DAILY_LIMIT) {
            return Result.fail("今日验证码发送次数已达上限");
        }
        redisTemplate.expire(dailyKey, 1, TimeUnit.DAYS);

        // 生成验证码
        String code = CodeUtil.generateCode();

        // 发送短信
        Result<Void> sendResult = smsService.sendCode(phone, code, type);
        if (!sendResult.getSuccess()) {
            return sendResult;
        }

        // 保存验证码记录
        VerificationCode codeRecord = new VerificationCode();
        codeRecord.setPhone(phone);
        codeRecord.setCode(code);
        codeRecord.setType(codeType);
        codeRecord.setExpireAt(LocalDateTime.now().plusMinutes(5));
        codeRecord.setUsed(false);
        codeMapper.insert(codeRecord);

        // 记录发送时间
        redisTemplate.opsForValue().set(intervalKey, String.valueOf(System.currentTimeMillis()), SMS_INTERVAL, TimeUnit.SECONDS);

        log.info("验证码已发送: phone={}, code={}", phone, code);

        return Result.success("验证码已发送");
    }
}