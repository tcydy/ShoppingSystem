package com.example.fusionsystem.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.fusionsystem.enity.Orders;
import com.example.fusionsystem.enity.UserNotice;

public interface IUserNoticeService extends IService<UserNotice> {

    /** 订单状态变更后通知买卖双方 */
    void pushOrderNotice(Orders orders, String action);

    /** 单人推送：先落库，再尝试 WebSocket 实时下发 */
    void push(UserNotice userNotice);

    long unreadCount();

    void readAll();
}
