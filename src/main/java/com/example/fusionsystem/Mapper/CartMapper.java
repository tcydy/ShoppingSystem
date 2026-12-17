package com.example.fusionsystem.mapper;

import java.math.BigDecimal;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.fusionsystem.enity.Cart;

@Mapper
public interface CartMapper extends BaseMapper<Cart> {
    //查询
    public List<Cart> list(Integer pageNum, Integer pageSize, String keyword, Integer userId);

    public BigDecimal summary(Integer userId);

}
