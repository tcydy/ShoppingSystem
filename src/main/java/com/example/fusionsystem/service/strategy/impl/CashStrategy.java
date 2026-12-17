package com.example.fusionsystem.service.strategy.impl;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

import com.example.fusionsystem.enity.Coupon;
import com.example.fusionsystem.service.strategy.CouponDiscountStrategy;

//无门槛代金卷
@Component
public class CashStrategy implements CouponDiscountStrategy {
    public int supportType() { return 3; }
    public BigDecimal apply(BigDecimal totalAmount, Coupon coupon) {
        return totalAmount.subtract(coupon.getAmount());
    }
}