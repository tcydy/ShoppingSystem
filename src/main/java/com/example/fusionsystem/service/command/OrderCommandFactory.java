package com.example.fusionsystem.service.command;

import com.example.fusionsystem.enity.OrderLog;
import com.example.fusionsystem.enity.Orders;
import com.example.fusionsystem.exception.ServiceException;
import com.example.fusionsystem.service.IOrdersService;
import com.example.fusionsystem.service.command.impl.CancelOrderCommand;
import com.example.fusionsystem.service.command.impl.CreateOrderCommand;
import com.example.fusionsystem.service.command.impl.PayOrderCommand;
import com.example.fusionsystem.service.command.impl.ReceiptOrderCommand;
import com.example.fusionsystem.service.command.impl.ShipOrderCommand;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

@Component
public class OrderCommandFactory {

    @Resource
    private OrderReceiver receiver;

    @Resource
    private IOrdersService ordersService;

    public OrderCommand create(String action, Orders order, Integer operatorId, String operatorRole,
                               Integer payType, String expressNo, String remark) {
        AbstractOrderCommand command;
        switch (action) {
            case "CREATE":
                command = new CreateOrderCommand(receiver, order, operatorId, operatorRole);
                break;
            case "PAY":
                command = new PayOrderCommand(receiver, order, operatorId, operatorRole, payType);
                break;
            case "SHIP":
                command = new ShipOrderCommand(receiver, order, operatorId, operatorRole, expressNo);
                break;
            case "RECEIPT":
                command = new ReceiptOrderCommand(receiver, order, operatorId, operatorRole);
                break;
            case "CANCEL":
                command = new CancelOrderCommand(receiver, order, operatorId, operatorRole);
                break;
            default:
                throw new ServiceException("605", "不支持的操作类型：" + action);
        }
        command.setRemark(remark);
        return command;
    }

    /** 撤销时用日志重建命令，这是「撤销不依赖内存」的关键 */
    public OrderCommand createFromLog(OrderLog log) {
        Orders order = ordersService.getById(log.getOrderId());
        if (order == null) {
            throw new ServiceException("605", "订单不存在，无法撤销");
        }
        return create(log.getAction(), order, log.getOperatorId(), log.getOperatorRole(),
                null, null, "撤销日志 #" + log.getId());
    }
}
