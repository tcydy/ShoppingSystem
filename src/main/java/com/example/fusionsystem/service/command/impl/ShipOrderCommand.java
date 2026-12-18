package com.example.fusionsystem.service.command.impl;

import cn.hutool.core.util.StrUtil;
import com.example.fusionsystem.enity.Orders;
import com.example.fusionsystem.exception.ServiceException;
import com.example.fusionsystem.service.command.AbstractOrderCommand;
import com.example.fusionsystem.service.command.OrderReceiver;

public class ShipOrderCommand extends AbstractOrderCommand {

    private final String expressNo;

    public ShipOrderCommand(OrderReceiver receiver, Orders order,
                            Integer operatorId, String operatorRole, String expressNo) {
        super(receiver, order, operatorId, operatorRole);
        this.expressNo = expressNo;
    }

    @Override
    public String action() {
        return "SHIP";
    }

    @Override
    public String actionName() {
        return "发货";
    }

    @Override
    public Integer afterStatus() {
        return 2;
    }

    @Override
    public void execute() {
        requireStatus(1, "只有待发货订单可以发货");
        if (StrUtil.isBlank(expressNo)) {
            throw new ServiceException("605", "请填写快递单号");
        }
        order.setExpressNo(expressNo);
        receiver.changeStatus(order, 2);
    }

    @Override
    public void undo() {
        requireStatus(2, "只有待收货订单可以撤销发货");
        receiver.clearExpressNo(order.getId());
        receiver.changeStatus(order, 1);
    }
}
