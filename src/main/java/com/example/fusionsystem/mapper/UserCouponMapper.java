package com.example.fusionsystem.mapper;

import java.time.LocalDateTime;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.cglib.core.Local;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.fusionsystem.enity.UserCoupon;

@Mapper
public interface UserCouponMapper extends BaseMapper<UserCoupon> {

    void removeByCouponIds(List<Integer> ids);

    List<UserCoupon> list(String keyword,Integer sort, Integer userId);

    void refresh(Integer userId,LocalDateTime now);
}
