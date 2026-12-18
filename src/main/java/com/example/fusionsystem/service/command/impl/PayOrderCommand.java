package com.example.fusionsystem.service.command.impl;

import com.example.fusionsystem.enity.Orders;
import com.example.fusionsystem.exception.ServiceException;
import com.example.fusionsystem.service.command.AbstractOrderCommand;
import com.example.fusionsystem.service.command.OrderReceiver;

import java.time.LocalDateTime;

public class PayOrderCommand extends AbstractOrderCommand {

    private final Integer payType;

    public PayOrderCommand(OrderReceiver receiver, Orders order,
                           Integer operatorId, String operatorRole, Integer payType) {
        super(receiver, order, operatorId, operatorRole);
        this.payType = payType;
    }

    @Override
    public String action() {
        return "PAY";
    }

    @Override
    public String actionName() {
        return "付款";
    }

    @Override
    public Integer afterStatus() {
        return 1;
    }

    @Override
    public void execute() {
        requireStatus(0, "只有待付款订单可以付款");
        if (payType == null) {
            throw new ServiceException("605", "请选择支付方式");
        }
        order.setPayType(payType);
        order.setPayTime(LocalDateTime.now());
        receiver.changeStatus(order, 1);
    }

    @Override
    public void undo() {
        requireStatus(1, "只有待发货订单可以撤销付款");
        receiver.clearPayInfo(order.getId());
        receiver.changeStatus(order, 0);
    }
}
