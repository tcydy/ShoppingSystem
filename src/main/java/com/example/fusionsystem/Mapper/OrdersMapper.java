package com.example.fusionsystem.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Select;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.fusionsystem.enity.Orders;

public interface OrdersMapper extends BaseMapper<Orders> {

    List<Orders> list(Integer status, Integer flag, String no, String goodsName, Integer userId, Integer goodsId,
            Integer userRate);

    @Select("select * from orders where no=#{orderNo} limit 1")
    Orders getByNo(String orderNo);
}
