package com.example.fusionsystem.service.command;

import com.example.fusionsystem.enity.Orders;
import com.example.fusionsystem.exception.ServiceException;

import java.util.Objects;

public abstract class AbstractOrderCommand implements OrderCommand {

    protected final OrderReceiver receiver;
    protected final Orders order;
    protected final Integer operatorId;
    protected final String operatorRole;

    /** 命令构造时立刻快照，避免 execute() 改了状态之后 beforeStatus 失真 */
    protected final Integer beforeStatus;

    protected String remark;

    protected AbstractOrderCommand(OrderReceiver receiver, Orders order,
                                   Integer operatorId, String operatorRole) {
        this.receiver = receiver;
        this.order = order;
        this.operatorId = operatorId;
        this.operatorRole = operatorRole;
        this.beforeStatus = order == null ? null : order.getStatus();
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    @Override
    public Integer orderId() {
        return order.getId();
    }

    @Override
    public String orderNo() {
        return order.getNo();
    }

    @Override
    public Integer beforeStatus() {
        return beforeStatus;
    }

    @Override
    public Integer operatorId() {
        return operatorId;
    }

    @Override
    public String operatorRole() {
        return operatorRole;
    }

    @Override
    public String remark() {
        return remark;
    }

    /** 状态机守卫：当前状态不对就不允许执行 */
    protected void requireStatus(Integer expected, String message) {
        if (!Objects.equals(order.getStatus(), expected)) {
            throw new ServiceException("605", message);
        }
    }
}
