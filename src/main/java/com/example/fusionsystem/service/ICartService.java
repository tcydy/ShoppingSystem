package com.example.fusionsystem.service;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.fusionsystem.common.PageResult;
import com.example.fusionsystem.enity.Cart;

public interface ICartService extends IService<Cart> {
    // 分页查询
    PageResult<Cart> findPage(Integer pageNum,Integer pageSize,String keyword,Integer userId);

    BigDecimal summary(Integer userId);

    void add(Cart cart);

}
