package com.example.fusionsystem.service.impl;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.fusionsystem.common.PageResult;
import com.example.fusionsystem.enity.Account;
import com.example.fusionsystem.enity.Orders;
import com.example.fusionsystem.mapper.OrdersMapper;
import com.example.fusionsystem.service.IOrdersService;
import com.example.fusionsystem.utils.TokenUtils;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class OrdersServiceImpl extends ServiceImpl<OrdersMapper, Orders> implements IOrdersService {

    private final OrdersMapper ordersMapper;
    OrdersServiceImpl(OrdersMapper ordersMapper) {
        this.ordersMapper = ordersMapper;
    }

    @Override
    public PageResult<Orders> findPage(Integer pageNum, Integer pageSize, Integer status, Integer flag, String no,
            String goodsName,Integer goodsId,Integer userRate) {
        // 1.设置分页参数
        PageHelper.startPage(pageNum, pageSize);
        // 2.执行查询
        Account account = TokenUtils.getCurrentUser();
        List<Orders> ordersList = ordersMapper.list(status,flag,no,goodsName,account.getId(),goodsId,userRate);
        // 3.解析查询结果，并封装
        Page<Orders> p = (Page<Orders>) ordersList;
        return new PageResult<Orders>(p.getTotal(), p.getResult());
    }

    @Override
    public Orders getByNo(String orderNo) {
        return ordersMapper.getByNo(orderNo);
    }

}
