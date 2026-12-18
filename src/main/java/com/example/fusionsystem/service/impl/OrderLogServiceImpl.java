package com.example.fusionsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.fusionsystem.enity.OrderLog;
import com.example.fusionsystem.mapper.OrderLogMapper;
import com.example.fusionsystem.service.IOrderLogService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderLogServiceImpl extends ServiceImpl<OrderLogMapper, OrderLog>
        implements IOrderLogService {

    @Override
    public OrderLog getLastActive(Integer orderId) {
        return this.getOne(new LambdaQueryWrapper<OrderLog>()
                .eq(OrderLog::getOrderId, orderId)
                .eq(OrderLog::getUndone, false)
                .orderByDesc(OrderLog::getId)
                .last("limit 1"));
    }

    @Override
    public List<OrderLog> listByOrderId(Integer orderId) {
        return this.list(new LambdaQueryWrapper<OrderLog>()
                .eq(OrderLog::getOrderId, orderId)
                .orderByDesc(OrderLog::getId));
    }
}
