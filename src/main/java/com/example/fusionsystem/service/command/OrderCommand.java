package com.example.fusionsystem.service.command;

public interface OrderCommand {

    String action();          // PAY / SHIP / RECEIPT / CANCEL / CREATE

    String actionName();      // 付款 / 发货 / 确认收货 / 取消订单

    Integer orderId();

    String orderNo();

    Integer beforeStatus();   // 构造命令那一刻的状态

    Integer afterStatus();    // 执行之后的状态

    Integer operatorId();

    String operatorRole();

    String remark();

    /** 正向执行 */
    void execute();

    /** 反向执行（撤销） */
    void undo();
}
