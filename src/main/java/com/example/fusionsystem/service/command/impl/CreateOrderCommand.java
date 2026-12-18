package com.example.fusionsystem.service.command.impl;

import com.example.fusionsystem.enity.Orders;
import com.example.fusionsystem.exception.ServiceException;
import com.example.fusionsystem.service.command.AbstractOrderCommand;
import com.example.fusionsystem.service.command.OrderReceiver;

public class CreateOrderCommand extends AbstractOrderCommand {

    public CreateOrderCommand(OrderReceiver receiver, Orders order,
                              Integer operatorId, String operatorRole) {
        super(receiver, order, operatorId, operatorRole);
    }

    @Override
    public String action() {
        return "CREATE";
    }

    @Override
    public String actionName() {
        return "创建订单";
    }

    @Override
    public Integer afterStatus() {
        return 0;
    }

    @Override
    public void execute() {
        // 下单逻辑已经在 OrdersController.save 里完成，这里只负责留痕
    }

    @Override
    public void undo() {
        throw new ServiceException("605", "创建订单不可撤销，请使用「取消订单」");
    }
}
