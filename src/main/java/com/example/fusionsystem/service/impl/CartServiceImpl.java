package com.example.fusionsystem.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.fusionsystem.enity.Cart;
import com.example.fusionsystem.enity.PageResult;
import com.example.fusionsystem.mapper.CartMapper;
import com.example.fusionsystem.service.ICartService;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class CartServiceImpl extends ServiceImpl<CartMapper, Cart> implements ICartService {

    private final CartMapper cartMapper;

    CartServiceImpl(CartMapper cartMapper) {
        this.cartMapper = cartMapper;
    }

    // 分页查询
    @Override
    public PageResult<Cart> findPage(Integer pageNum, Integer pageSize, String keyword, Integer userId) {

        // 1.设置分页参数
        PageHelper.startPage(pageNum, pageSize);
        // 2.执行查询
        List<Cart> cartList = cartMapper.list(pageNum, pageSize, keyword, userId);
        // 3.解析查询结果，并封装
        Page<Cart> p = (Page<Cart>) cartList;
        return new PageResult<Cart>(p.getTotal(), p.getResult());
    }
}
