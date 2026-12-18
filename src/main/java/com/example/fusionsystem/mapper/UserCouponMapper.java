package com.example.fusionsystem.mapper;

import java.time.LocalDateTime;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.fusionsystem.enity.UserCoupon;

@Mapper
public interface UserCouponMapper extends BaseMapper<UserCoupon> {

    void removeByCouponIds(@Param("ids") List<Integer> ids);

    List<UserCoupon> list(IPage<UserCoupon> page,
            @Param("keyword") String keyword,
            @Param("sort") Integer sort,
            @Param("userId") Integer userId);

    void refresh(@Param("userId") Integer userId, @Param("now") LocalDateTime now);
}
