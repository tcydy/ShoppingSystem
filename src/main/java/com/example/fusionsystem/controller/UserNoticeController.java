package com.example.fusionsystem.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.fusionsystem.common.Result;
import com.example.fusionsystem.enity.Account;
import com.example.fusionsystem.enity.UserNotice;
import com.example.fusionsystem.service.IUserNoticeService;
import com.example.fusionsystem.utils.TokenUtils;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/userNotice")
public class UserNoticeController {

    @Resource
    private IUserNoticeService userNoticeService;

    // 我的通知分页：type 传 0/1 只看订单/系统，isRead 传 0/1 只看未读/已读
    @GetMapping("/page")
    public Result findPage(@RequestParam(defaultValue = "1") Integer pageNum,
                           @RequestParam(defaultValue = "10") Integer pageSize,
                           @RequestParam(required = false) Integer type,
                           @RequestParam(required = false) Integer isRead) {
        Account current = TokenUtils.getCurrentUser();

        LambdaQueryWrapper<UserNotice> wrapper = new LambdaQueryWrapper<>();
        // userId 在各身份表里独立自增，必须和 role 一起才能唯一定位收件人
        wrapper.eq(UserNotice::getUserId, current.getId())
               .eq(UserNotice::getRole, UserNotice.codeOf(current.getRole()))
               .orderByDesc(UserNotice::getCreateTime);

        if (type != null) {
            wrapper.eq(UserNotice::getType, type);
        }
        if (isRead != null) {
            wrapper.eq(UserNotice::getIsRead, isRead);
        }
        return Result.success(userNoticeService.page(new Page<>(pageNum, pageSize), wrapper));
    }

    @GetMapping("/unread/count")
    public Result unreadCount() {
        return Result.success(userNoticeService.unreadCount());
    }

    @PostMapping("/read/{id}")
    public Result read(@PathVariable Integer id) {
        Account current = TokenUtils.getCurrentUser();
        UserNotice notice = userNoticeService.getById(id);
        if (!belongsTo(notice, current)) {
            return Result.error("605", "通知不存在");
        }
        notice.setIsRead(true);
        userNoticeService.updateById(notice);
        return Result.success();
    }

    @PostMapping("/read/all")
    public Result readAll() {
        userNoticeService.readAll();
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        Account current = TokenUtils.getCurrentUser();
        UserNotice notice = userNoticeService.getById(id);
        if (!belongsTo(notice, current)) {
            return Result.error("605", "通知不存在");
        }
        userNoticeService.removeById(id);
        return Result.success();
    }

    /** 通知是否属于当前登录的这个人（id + 身份 双匹配） */
    private boolean belongsTo(UserNotice notice, Account current) {
        return notice != null
                && current != null
                && current.getId().equals(notice.getUserId())
                && Integer.valueOf(UserNotice.codeOf(current.getRole())).equals(notice.getRole());
    }
}
