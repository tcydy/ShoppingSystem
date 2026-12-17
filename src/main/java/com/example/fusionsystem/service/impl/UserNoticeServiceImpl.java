package com.example.fusionsystem.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSON;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.fusionsystem.common.WebSocketServer;
import com.example.fusionsystem.enity.Orders;
import com.example.fusionsystem.enity.UserNotice;
import com.example.fusionsystem.mapper.UserCouponMapper;
import com.example.fusionsystem.mapper.UserNoticeMapper;
import com.example.fusionsystem.service.IUserNoticeService;
import com.example.fusionsystem.utils.TokenUtils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
public class UserNoticeServiceImpl extends ServiceImpl<UserNoticeMapper, UserNotice>
        implements IUserNoticeService {

    private final UserNoticeMapper userNoticeMapper;

    UserNoticeServiceImpl(UserNoticeMapper userNoticeMapper) {
        this.userNoticeMapper = userNoticeMapper;
    }

    /** 下标就是 orders.status 的值 */
    private static final String[] STATUS_TEXT = { "待付款", "待发货", "待收货", "已完成", "已取消", "待退款", "已退款" };

    @Override
    public void pushOrderNotice(Orders orders, String action) {
        if (orders == null || orders.getUserId() == null || orders.getSellerId() == null) {
            return;
        }

        int status = orders.getStatus() == null ? 0 : orders.getStatus();
        String statusText = (status >= 0 && status < STATUS_TEXT.length) ? STATUS_TEXT[status] : "未知";

        String title = "订单" + action;
        String content = "订单 " + orders.getNo() + " " + action + "，当前状态：" + statusText;

        UserNotice sellerNotice = new UserNotice();
        sellerNotice.setUserId(orders.getSellerId());
        sellerNotice.setType(0);
        sellerNotice.setTitle(title);
        sellerNotice.setContent(content);
        sellerNotice.setOrderId(orders.getId());
        sellerNotice.setOrderNo(orders.getNo());

        UserNotice userNotice = new UserNotice();
        userNotice.setUserId(orders.getUserId());
        userNotice.setType(0);
        userNotice.setTitle(title);
        userNotice.setContent(content);
        userNotice.setOrderId(orders.getId());
        userNotice.setOrderNo(orders.getNo());

        // 买家
        push(userNotice);

        // 卖家
        push(sellerNotice);

    }

    @Override
    public void push(UserNotice notice) {
        if (notice.getUserId() == null) {
            return;
        }
        try {
            notice.setIsRead(false);
            notice.setCreateTime(LocalDateTime.now());
            userNoticeMapper.insert(notice);

            // 实时推送：推不出去不影响业务，消息已经在库里
            JSONObject json = JSONUtil.parseObj(notice);;

            boolean online = WebSocketServer.sendToUser(notice.getUserId(), json.toString());
            log.info("订单通知已生成 userId={}, online={}, title={}", notice.getUserId(), online, notice.getTitle());
        } catch (Exception e) {
            // 通知失败绝不能把订单主流程带崩
            log.error("订单通知生成失败 userId={}, title={}", notice.getUserId(), notice.getTitle(), e);
        }
    }

    @Override
    public long unreadCount() {
        Integer userId = TokenUtils.getCurrentUser().getId();
        return this.count(new LambdaQueryWrapper<UserNotice>()
                .eq(UserNotice::getUserId, userId)
                .eq(UserNotice::getIsRead, false));
    }

    @Override
    public void readAll() {
        Integer userId = TokenUtils.getCurrentUser().getId();
        this.update(new LambdaUpdateWrapper<UserNotice>()
                .eq(UserNotice::getUserId, userId)
                .eq(UserNotice::getIsRead, false)
                .set(UserNotice::getIsRead, true));
    }
}
