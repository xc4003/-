package com.example.demo.vo;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

/**
 * 用户信息VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserVO {

    private Long id;
    private String phone;
    private String nickname;
}