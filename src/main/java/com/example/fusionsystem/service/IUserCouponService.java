package com.example.fusionsystem.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.fusionsystem.common.PageResult;
import com.example.fusionsystem.enity.UserCoupon;

public interface IUserCouponService extends IService<UserCoupon> {

    void removeByCouponIds(List<Integer> ids);

    void deleteByCouponId(Integer id);

    PageResult<UserCoupon> findPage(Integer pageNum, Integer pageSize, Boolean isUser, Integer sort, String keyword);

    void refresh();
}
