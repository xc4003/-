package com.example.demo.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class PayVO {
    private Integer id;
    private String payNo;
    private String orderNo;
    private Integer userId;
    private BigDecimal amount;
    private Integer deleted;
    private Date createTime;
    private Date updateTime;
}