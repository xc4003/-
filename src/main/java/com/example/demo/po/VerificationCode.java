package com.example.demo.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 验证码实体
 */
@Data
@TableName("verification_code")
public class VerificationCode {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String phone;

    private String code;

    private Integer type;  // 1-注册, 2-找回密码

    private LocalDateTime expireAt;

    private Boolean used;

    private LocalDateTime createdAt;
}