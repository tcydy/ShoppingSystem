package com.example.fusionsystem.service.strategy.impl;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

import com.example.fusionsystem.enity.Coupon;
import com.example.fusionsystem.service.strategy.CouponDiscountStrategy;

//满减卷
@Component
public class FullReductionStrategy implements CouponDiscountStrategy {
    public int supportType() { return 1; }
    public BigDecimal apply(BigDecimal totalAmount, Coupon coupon) {
        if (totalAmount.compareTo(coupon.getThreshold()) < 0) return totalAmount;
        return totalAmount.subtract(coupon.getAmount());
    }
}
