package com.example.fusionsystem.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.fusionsystem.enity.Orders;

public interface OrdersMapper extends BaseMapper<Orders> {

    List<Orders> list(IPage<Orders> page,
            @Param("status") Integer status,
            @Param("flag") Integer flag,
            @Param("no") String no,
            @Param("goodsName") String goodsName,
            @Param("userId") Integer userId,
            @Param("goodsId") Integer goodsId,
            @Param("userRate") Integer userRate);

    @Select("select * from orders where no=#{orderNo} limit 1")
    Orders getByNo(@Param("orderNo") String orderNo);
}
