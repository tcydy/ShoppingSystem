package com.example.fusionsystem.service.impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.fusionsystem.enity.UserCoupon;
import com.example.fusionsystem.mapper.UserCouponMapper;
import com.example.fusionsystem.service.IUserCouponService;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class UserCouponServiceImpl extends ServiceImpl<UserCouponMapper, UserCoupon> implements IUserCouponService {
    
    private final UserCouponMapper userCouponMapper;

    UserCouponServiceImpl(UserCouponMapper userCouponMapper) {
        this.userCouponMapper = userCouponMapper;
    }
    @Override
    public void removeByCouponIds(List<Integer> ids) {
        userCouponMapper.removeByCouponIds(ids);
    }

}
