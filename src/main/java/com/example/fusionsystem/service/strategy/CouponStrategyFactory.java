package com.example.fusionsystem.service.strategy;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

@Component
public class CouponStrategyFactory {
    private final Map<Integer, CouponDiscountStrategy> map;

    public CouponStrategyFactory(List<CouponDiscountStrategy> strategies) {
        this.map = strategies.stream()
                .collect(Collectors.toMap(CouponDiscountStrategy::supportType, s -> s));
    }

    public CouponDiscountStrategy get(int type) {
        return map.get(type);
    }
}
