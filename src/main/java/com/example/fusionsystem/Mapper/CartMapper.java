package com.example.fusionsystem.mapper;

import java.math.BigDecimal;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.fusionsystem.enity.Cart;

@Mapper
public interface CartMapper extends BaseMapper<Cart> {
    //查询（分页由 MyBatis-Plus 的分页插件自动追加 limit / count）
    public List<Cart> list(IPage<Cart> page,
            @Param("keyword") String keyword,
            @Param("userId") Integer userId);

    public BigDecimal summary(@Param("userId") Integer userId);

}
