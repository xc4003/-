package com.example.demo.request;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PayRequest {
    private String payNo;
    private String orderNo;
    private Integer userId;
    private BigDecimal amount;
    private Integer deleted;
}