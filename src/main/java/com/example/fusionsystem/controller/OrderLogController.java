package com.example.fusionsystem.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.fusionsystem.common.Result;
import com.example.fusionsystem.enity.OrderLog;
import com.example.fusionsystem.enity.Orders;
import com.example.fusionsystem.service.IOrderLogService;
import com.example.fusionsystem.service.IOrdersService;
import com.example.fusionsystem.service.IUserNoticeService;
import com.example.fusionsystem.service.command.OrderCommandInvoker;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orderLog")
public class OrderLogController {

    @Resource
    private IOrderLogService orderLogService;

    @Resource
    private OrderCommandInvoker commandInvoker;

    @Resource
    private IOrdersService ordersService;

    @Resource
    private IUserNoticeService userNoticeService;

    // 某订单的操作流水（时间线）
    @GetMapping("/list/{orderId}")
    public Result listByOrder(@PathVariable Integer orderId) {
        return Result.success(orderLogService.listByOrderId(orderId));
    }

    // 后台操作日志分页
    @GetMapping("/page")
    public Result page(@RequestParam(defaultValue = "1") Integer pageNum,
                       @RequestParam(defaultValue = "10") Integer pageSize,
                       @RequestParam(defaultValue = "") String orderNo) {
        LambdaQueryWrapper<OrderLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(orderNo), OrderLog::getOrderNo, orderNo)
               .orderByDesc(OrderLog::getId);
        return Result.success(orderLogService.page(new Page<>(pageNum, pageSize), wrapper));
    }

    // 撤销
    @PostMapping("/undo/{logId}")
    public Result undo(@PathVariable Integer logId) {
        OrderLog undoLog = commandInvoker.undo(logId);
        Orders order = ordersService.getById(undoLog.getOrderId());
        if (order != null) {
            userNoticeService.pushOrderNotice(order, "已撤销" + undoLog.getActionName());
        }
        return Result.success(undoLog);
    }
}
