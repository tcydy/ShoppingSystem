package com.example.fusionsystem.service.strategy;

import java.math.BigDecimal;

import com.example.fusionsystem.enity.Coupon;

public interface CouponDiscountStrategy {
    int supportType();                       // 支持的券类型
    BigDecimal apply(BigDecimal totalAmount, Coupon coupon); // 返回优惠后的商品金额
}
