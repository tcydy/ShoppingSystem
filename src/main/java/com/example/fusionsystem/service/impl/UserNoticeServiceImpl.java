package com.example.fusionsystem.service.impl;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.fusionsystem.common.WebSocketServer;
import com.example.fusionsystem.enity.Account;
import com.example.fusionsystem.enity.Orders;
import com.example.fusionsystem.enity.UserNotice;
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
        if (orders == null) {
            return;
        }
        if (orders.getUserId() == null && orders.getSellerId() == null) {
            return;
        }

        int status = orders.getStatus() == null ? 0 : orders.getStatus();
        String statusText = (status >= 0 && status < STATUS_TEXT.length) ? STATUS_TEXT[status] : "未知";

        String title = "订单" + action;
        String content = "订单 " + orders.getNo() + " " + action + "，当前状态：" + statusText;

        // 买家：sys_user 表的 id，身份 0
        if (orders.getUserId() != null) {
            push(buildNotice(orders.getUserId(), UserNotice.ROLE_BUYER, title, content, orders));
        }

        // 商家：sys_seller 表的 id，身份 1
        if (orders.getSellerId() != null) {
            push(buildNotice(orders.getSellerId(), UserNotice.ROLE_SELLER, title, content, orders));
        }
    }

    @Override
    public void pushSystemNotice(Integer userId, int role, String title, String content) {
        if (userId == null) {
            return;
        }
        UserNotice notice = new UserNotice();
        notice.setUserId(userId);
        notice.setRole(role);
        notice.setType(1);
        notice.setTitle(title);
        notice.setContent(content);
        push(notice);
    }

    @Override
    public void push(UserNotice notice) {
        if (notice == null || notice.getUserId() == null) {
            return;
        }
        // role 是表的非空列，漏设会直接插入失败，这里兜底成买家并告警
        if (notice.getRole() == null) {
            notice.setRole(UserNotice.ROLE_BUYER);
            log.warn("通知未指定身份 role，已按买家(0)落库：userId={}, title={}", notice.getUserId(), notice.getTitle());
        }
        if (notice.getType() == null) {
            notice.setType(0);
        }
        try {
            notice.setIsRead(false);
            notice.setCreateTime(LocalDateTime.now());
            userNoticeMapper.insert(notice);

            // 实时推送：推不出去不影响业务，消息已经在库里
            JSONObject json = JSONUtil.parseObj(notice);

            // 实时推送：按 role + userId 双条件定位收件人，买卖同号不会串
            boolean online = WebSocketServer.sendToUser(notice.getRole(), notice.getUserId(), json.toString());
            log.info("通知已生成 userId={}, role={}, online={}, title={}",
                    notice.getUserId(), notice.getRole(), online, notice.getTitle());
        } catch (Exception e) {
            // 通知失败绝不能把订单主流程带崩
            log.error("通知生成失败 userId={}, role={}, title={}",
                    notice.getUserId(), notice.getRole(), notice.getTitle(), e);
        }
    }

    @Override
    public long unreadCount() {
        Account current = TokenUtils.getCurrentUser();
        return this.count(new LambdaQueryWrapper<UserNotice>()
                .eq(UserNotice::getUserId, current.getId())
                .eq(UserNotice::getRole, UserNotice.codeOf(current.getRole()))
                .eq(UserNotice::getIsRead, false));
    }

    @Override
    public void readAll() {
        Account current = TokenUtils.getCurrentUser();
        this.update(new LambdaUpdateWrapper<UserNotice>()
                .eq(UserNotice::getUserId, current.getId())
                .eq(UserNotice::getRole, UserNotice.codeOf(current.getRole()))
                .eq(UserNotice::getIsRead, false)
                .set(UserNotice::getIsRead, true));
    }

    private UserNotice buildNotice(Integer userId, int role, String title, String content, Orders orders) {
        UserNotice notice = new UserNotice();
        notice.setUserId(userId);
        notice.setRole(role);
        notice.setType(0);
        notice.setTitle(title);
        notice.setContent(content);
        notice.setOrderId(orders.getId());
        notice.setOrderNo(orders.getNo());
        return notice;
    }
}
