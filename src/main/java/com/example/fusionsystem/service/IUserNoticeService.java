package com.example.fusionsystem.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.fusionsystem.enity.Orders;
import com.example.fusionsystem.enity.UserNotice;

public interface IUserNoticeService extends IService<UserNotice> {

    /** 订单状态变更后通知买卖双方（买家 role=0，商家 role=1） */
    void pushOrderNotice(Orders orders, String action);

    /** 单人推送：先落库，再尝试 WebSocket 实时下发。role 必须已设置 */
    void push(UserNotice userNotice);

    /** 给指定身份的用户推一条系统通知（role：0-买家 1-商家 2-管理员） */
    void pushSystemNotice(Integer userId, int role, String title, String content);

    long unreadCount();

    void readAll();
}
