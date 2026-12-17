package com.example.fusionsystem.service.impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.fusionsystem.common.PageResult;
import com.example.fusionsystem.enity.UserCoupon;
import com.example.fusionsystem.mapper.UserCouponMapper;
import com.example.fusionsystem.service.IUserCouponService;
import com.example.fusionsystem.utils.TokenUtils;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;

import java.time.LocalDateTime;
import java.util.ArrayList;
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
    @Override
    public void deleteByCouponId(Integer id) {
        List<Integer> ids =new ArrayList<>();
        ids.add(id);
        userCouponMapper.removeByCouponIds(ids);
    }
    @Override
    public PageResult<UserCoupon> findPage(Integer pageNum, Integer pageSize, Boolean isUser, Integer sort, String keyword) {
        // 1.设置分页参数
        PageHelper.startPage(pageNum, pageSize);
        // 2.执行查询
        Integer userId = null;
        if (isUser) {
            userId = TokenUtils.getCurrentUser().getId();
        }
        List<UserCoupon> userCouponList = userCouponMapper.list(keyword,sort,userId);
        // 3.解析查询结果，并封装
        Page<UserCoupon> p = (Page<UserCoupon>) userCouponList;
        return new PageResult<UserCoupon>(p.getTotal(), p.getResult());
    }
    @Override
    public void refresh() {
        Integer userId = TokenUtils.getCurrentUser().getId();
        userCouponMapper.refresh(userId,LocalDateTime.now());
    }

}
