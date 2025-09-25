package com.example.ddd.domain.model;

/**
 * 订单状态枚举
 */
public enum OrderStatus {
    CREATED,    // 已创建
    SUBMITTED,  // 已提交
    PAID,       // 已支付
    CANCELLED   // 已取消
}