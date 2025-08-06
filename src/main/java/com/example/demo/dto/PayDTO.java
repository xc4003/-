package com.example.demo.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PayDTO {
    private Integer id;
    private String payNo;
    private String orderNo;
    private Integer userId;
    private BigDecimal amount;
    private Integer deleted;
}