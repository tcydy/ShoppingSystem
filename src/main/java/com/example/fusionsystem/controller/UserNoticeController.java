package com.example.fusionsystem.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.fusionsystem.common.Result;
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

    // 我的通知分页：type 传 ORDER 只看订单，isRead 传 0/1 只看未读/已读
    @GetMapping("/page")
    public Result findPage(@RequestParam(defaultValue = "1") Integer pageNum,
                           @RequestParam(defaultValue = "10") Integer pageSize,
                           @RequestParam(required = false) Integer type,
                           @RequestParam(required = false) Integer isRead) {
        Integer userId = TokenUtils.getCurrentUser().getId();

        LambdaQueryWrapper<UserNotice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserNotice::getUserId, userId)
               .orderByDesc(UserNotice::getCreateTime);

        if (type!=null) {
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
        Integer userId = TokenUtils.getCurrentUser().getId();
        UserNotice notice = userNoticeService.getById(id);
        if (notice == null || !userId.equals(notice.getUserId())) {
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
        Integer userId = TokenUtils.getCurrentUser().getId();
        UserNotice notice = userNoticeService.getById(id);
        if (notice == null || !userId.equals(notice.getUserId())) {
            return Result.error("605", "通知不存在");
        }
        userNoticeService.removeById(id);
        return Result.success();
    }
}
