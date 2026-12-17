package com.example.fusionsystem.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.fusionsystem.common.Result;
import com.example.fusionsystem.enity.Coupon;
import com.example.fusionsystem.service.ICouponService;
import com.example.fusionsystem.service.IUserCouponService;

import jakarta.annotation.Resource;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;


/*前端控制器*/
@RestController
@RequestMapping("/coupon")
public class CouponController {
    @Resource
    private ICouponService couponService;

    @Resource
    private IUserCouponService userCouponService;

    @PostMapping
    public Result save(@RequestBody Coupon coupon) {
        coupon.setCreateTime(LocalDateTime.now());
        return Result.success(couponService.saveOrUpdate(coupon));
    }
    

    @Transactional
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        userCouponService.deleteByCouponId(id);
        return Result.success(couponService.removeById(id));
    }

    @Transactional
    @PostMapping("/del/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        //删除优惠卷
        couponService.removeByIds(ids);
        //删除用户已有的优惠卷
        userCouponService.removeByCouponIds(ids);
        return Result.success();
    }

    @GetMapping
    public Result findAll() {
        return Result.success(couponService.list());
    }

    @GetMapping("/{id}")
    public Result findOne(@PathVariable Integer id) {
        return Result.success(couponService.getById(id));
    }

    @GetMapping("/page")
    public Result findPage(@RequestParam Integer pageNum,
            @RequestParam Integer pageSize,
            @RequestParam(defaultValue = "") String keyword) {
        LambdaQueryWrapper<Coupon> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Coupon::getId);

        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.like(Coupon::getName, keyword);
        }
        return Result.success(couponService.page(new Page<>(pageNum, pageSize), queryWrapper));
    }

}
