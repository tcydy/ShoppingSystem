package com.example.fusionsystem.service.impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.fusionsystem.enity.Coupon;
import com.example.fusionsystem.mapper.CouponMapper;
import com.example.fusionsystem.service.ICouponService;
import org.springframework.stereotype.Service;

@Service
public class CouponServiceImpl extends ServiceImpl<CouponMapper, Coupon> implements ICouponService {

}
