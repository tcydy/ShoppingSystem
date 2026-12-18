package com.example.fusionsystem.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.fusionsystem.common.PageResult;
import com.example.fusionsystem.enity.Account;
import com.example.fusionsystem.enity.Orders;
import com.example.fusionsystem.mapper.OrdersMapper;
import com.example.fusionsystem.service.IOrdersService;
import com.example.fusionsystem.utils.TokenUtils;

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
            String goodsName, Integer goodsId, Integer userRate) {
        // 1.构建分页对象（MyBatis-Plus 分页插件自动生成 count 与 limit）
        Page<Orders> page = new Page<>(pageNum, pageSize);
        // 2.执行查询，结果与总条数会回填到 page
        Account account = TokenUtils.getCurrentUser();
        List<Orders> ordersList = ordersMapper.list(page, status, flag, no, goodsName, account.getId(), goodsId,
                userRate);
        // 3.封装返回
        return new PageResult<Orders>(page.getTotal(), ordersList);
    }

    @Override
    public Orders getByNo(String orderNo) {
        return ordersMapper.getByNo(orderNo);
    }

}
