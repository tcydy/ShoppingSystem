package com.example.fusionsystem.service.command.impl;

import com.example.fusionsystem.enity.Orders;
import com.example.fusionsystem.service.command.AbstractOrderCommand;
import com.example.fusionsystem.service.command.OrderReceiver;

public class ReceiptOrderCommand extends AbstractOrderCommand {

    public ReceiptOrderCommand(OrderReceiver receiver, Orders order,
                               Integer operatorId, String operatorRole) {
        super(receiver, order, operatorId, operatorRole);
    }

    @Override
    public String action() {
        return "RECEIPT";
    }

    @Override
    public String actionName() {
        return "确认收货";
    }

    @Override
    public Integer afterStatus() {
        return 3;
    }

    @Override
    public void execute() {
        requireStatus(2, "只有待收货订单可以确认收货");
        receiver.changeStatus(order, 3);
    }

    @Override
    public void undo() {
        requireStatus(3, "只有已完成订单可以撤销收货");
        receiver.changeStatus(order, 2);
    }
}
