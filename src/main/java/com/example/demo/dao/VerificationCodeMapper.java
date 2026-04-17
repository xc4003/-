package com.example.demo.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.po.VerificationCode;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.time.LocalDateTime;

/**
 * 验证码Mapper
 */
@Mapper
public interface VerificationCodeMapper extends BaseMapper<VerificationCode> {

    /**
     * 查询最新的有效验证码
     */
    @Select("SELECT * FROM verification_code WHERE phone = #{phone} AND type = #{type} AND used = 0 AND expire_at > #{now} ORDER BY created_at DESC LIMIT 1")
    VerificationCode findLatestValid(@Param("phone") String phone, @Param("type") Integer type, @Param("now") LocalDateTime now);
}