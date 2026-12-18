package com.example.fusionsystem.service.command.impl;

import com.example.fusionsystem.enity.Orders;
import com.example.fusionsystem.exception.ServiceException;
import com.example.fusionsystem.service.command.AbstractOrderCommand;
import com.example.fusionsystem.service.command.OrderReceiver;

public class CancelOrderCommand extends AbstractOrderCommand {

    public CancelOrderCommand(OrderReceiver receiver, Orders order,
                              Integer operatorId, String operatorRole) {
        super(receiver, order, operatorId, operatorRole);
    }

    @Override
    public String action() {
        return "CANCEL";
    }

    @Override
    public String actionName() {
        return "取消订单";
    }

    @Override
    public Integer afterStatus() {
        // 未付款直接关闭；已付款进待退款
        return beforeStatus != null && beforeStatus == 0 ? 4 : 5;
    }

    @Override
    public void execute() {
        if (beforeStatus == null || (beforeStatus != 0 && beforeStatus != 1 && beforeStatus != 2)) {
            throw new ServiceException("605", "当前状态不可取消");
        }
        receiver.restoreStock(order);
        receiver.releaseCoupon(order);
        receiver.changeStatus(order, afterStatus());
    }

    @Override
    public void undo() {
        int current = order.getStatus() == null ? -1 : order.getStatus();
        if (current != 4 && current != 5) {
            throw new ServiceException("605", "只有已取消的订单可以撤销取消");
        }
        // 先把资源占回去，再恢复订单状态
        receiver.deductStock(order);
        if (current == 5) {
            receiver.occupyCoupon(order);
        }
        receiver.changeStatus(order, beforeStatus);
    }
}
