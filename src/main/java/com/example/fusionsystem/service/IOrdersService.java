package com.example.fusionsystem.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.fusionsystem.enity.Orders;
import com.example.fusionsystem.enity.PageResult;

public interface IOrdersService extends IService<Orders> {

    PageResult<Orders> findPage(Integer pageNum, Integer pageSize, Integer status, Integer flag, String no,
            String goodsName, Integer goodsId, Integer userRate);

    Orders getByNo(String orderNo);

}
