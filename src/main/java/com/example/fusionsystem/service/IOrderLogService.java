package com.example.fusionsystem.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.fusionsystem.enity.OrderLog;

import java.util.List;

public interface IOrderLogService extends IService<OrderLog> {

    /** 该订单最后一条「还没被撤销」的记录 */
    OrderLog getLastActive(Integer orderId);

    List<OrderLog> listByOrderId(Integer orderId);
}
