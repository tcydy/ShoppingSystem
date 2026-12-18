package com.example.fusionsystem.controller;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.fusionsystem.common.PageResult;
import com.example.fusionsystem.common.Result;
import com.example.fusionsystem.enity.Coupon;
import com.example.fusionsystem.enity.Goods;
import com.example.fusionsystem.enity.UserCoupon;
import com.example.fusionsystem.service.ICouponService;
import com.example.fusionsystem.service.IUserCouponService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

/*前端控制器*/
@Slf4j
@RestController
@RequestMapping("/userCoupon")
public class UserCouponController {
    @Resource
    private IUserCouponService userCouponService;
    @Resource
    private ICouponService couponService;

    @Transactional(rollbackFor = Exception.class)
    @PostMapping
    public Result save(@RequestBody UserCoupon userCoupon) {
        Integer couponId = userCoupon.getCouponId();

        // 扣减，条件：id 匹配并且剩余数量 > 0
        boolean updateSuccess = couponService.update(new LambdaUpdateWrapper<Coupon>()
                .eq(Coupon::getId, couponId)
                .gt(Coupon::getRemainCount, 0)
                .setSql("remain_count = remain_count - 1"));

        if (!updateSuccess) {
            // 更新失败 = 没有符合条件的数据，要么券不存在，要么库存为 0
            return Result.error("605","优惠券已领完或不存在");
        }

        userCoupon.setCreateTime(LocalDateTime.now());
        userCouponService.saveOrUpdate(userCoupon);
        return Result.success();
    }

    // 按用户刷新优惠卷状态（场景：用户打开自己的优惠卷）
    @PostMapping("/refresh")
    public Result refresh() {
        userCouponService.refresh();
        return Result.success();
    }

    @Transactional
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        userCouponService.removeById(id);
        return Result.success();
    }

    @Transactional
    @PostMapping("/del/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        // 删除优惠卷
        userCouponService.removeByIds(ids);
        return Result.success();
    }

    @GetMapping
    public Result findAll() {
        return Result.success(userCouponService.list());
    }

    @GetMapping("/{id}")
    public Result findOne(@PathVariable Integer id) {
        return Result.success(userCouponService.getById(id));
    }

    // 分页查找（筛选：用户id/全部，排序方式（更新/到期），优惠卷名）
    @GetMapping("/page")
    public Result findPage(@RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "5") Integer pageSize,
            @RequestParam Boolean isUser, // t-只找该用户的，f-全部
            @RequestParam(defaultValue = "0") Integer sort, // 0-更新时间，1-到期时间
            @RequestParam(defaultValue = "") String keyword) {
        log.info("分页查询：{},{},{},{},{}", pageNum, pageSize, isUser, sort, keyword);
        PageResult<UserCoupon> pageResult = userCouponService.findPage(pageNum, pageSize, isUser, sort, keyword);
        return Result.success(pageResult);
    }

}
