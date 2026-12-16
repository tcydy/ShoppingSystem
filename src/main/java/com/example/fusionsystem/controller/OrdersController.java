package com.example.fusionsystem.controller;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.fusionsystem.common.Result;
import com.example.fusionsystem.enity.Account;
import com.example.fusionsystem.enity.Address;
import com.example.fusionsystem.enity.Coupon;
import com.example.fusionsystem.enity.Goods;
import com.example.fusionsystem.enity.Orders;
import com.example.fusionsystem.enity.UserCoupon;
import com.example.fusionsystem.service.IAddressService;
import com.example.fusionsystem.service.ICouponService;
import com.example.fusionsystem.service.IGoodsService;
import com.example.fusionsystem.service.IOrdersService;
import com.example.fusionsystem.service.IUserCouponService;
import com.example.fusionsystem.service.IUserService;
import com.example.fusionsystem.utils.TokenUtils;

import jakarta.annotation.Resource;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

/*前端控制器*/
@RestController
@RequestMapping("/orders")
public class OrdersController {

    @Resource
    private IOrdersService ordersService;

    @Resource
    private IGoodsService goodsService;

    @Resource
    private IAddressService addressService;

    @Resource
    private IUserService userService;

    @Resource
    private ICouponService couponService;

    @Resource
    private IUserCouponService userCouponService;

    @Transactional
    @PostMapping
    public Result save(@RequestBody Orders orders) {
        // 最大重试次数
        final int MAX_RETRY = 1000;
        int retryCount = 0;

        // 生成并校验唯一订单号
        if (orders.getId() == null) {
            String orderNo;
            Goods goods = goodsService.getById(orders.getGoodsId());
            // 库存足够
            if (orders.getNumber().compareTo(goods.getNumber()) <= 0) {
                // 先补全基础业务字段（避免空字段）
                orders.setGoodsName(goods.getName());
                orders.setGoodsImg(goods.getImg());
                orders.setSellerId(goods.getSellerId());

                // 此用户不是管理员
                if (userService.getById(TokenUtils.getCurrentUser().getId()) != null) {
                    orders.setUserId(TokenUtils.getCurrentUser().getId());
                }

                orders.setGoodsPrice(goods.getPrice());

                BigDecimal totalAmount = goods.getPrice().multiply(new BigDecimal(orders.getNumber()));
                orders.setTotalAmount(totalAmount);

                BigDecimal payAmount = totalAmount.add(orders.getShipPrice());
                if (orders.getUserCouponId() != null) {
                    UserCoupon userCoupon = userCouponService.getById(orders.getUserCouponId());
                    if (userCoupon != null) {
                        Coupon coupon = couponService.getById(userCoupon.getCouponId());
                        LocalDateTime now = LocalDateTime.now();
                        if (coupon != null && userCoupon.getStatus() == 1) {
                            // 未超时
                            if (!now.isBefore(userCoupon.getStartTime()) && !now.isAfter(userCoupon.getEndTime())) {
                                // 无门槛代金卷
                                if (coupon.getType() == 3) {
                                    payAmount = totalAmount.subtract(coupon.getAmount());
                                    // 设置优惠卷已使用
                                    userCoupon.setStatus(2);
                                }
                                // 有门槛
                                else {
                                    if (totalAmount.compareTo(coupon.getThreshold()) >= 0) {
                                        // 满减卷
                                        if (coupon.getType() == 1) {
                                            payAmount = totalAmount.subtract(coupon.getAmount());
                                        }
                                        // 折扣卷
                                        else if (coupon.getType() == 2) {
                                            payAmount = totalAmount.multiply(coupon.getAmount());
                                        }
                                    }
                                }
                            }
                            // 超时
                            else {
                                userCoupon.setStatus(3);
                            }
                        }
                    }
                    userCouponService.updateById(userCoupon);
                    // 负数纠正为0
                    if (payAmount.compareTo(new BigDecimal(0)) < 0) {
                        payAmount = new BigDecimal(0);
                    }

                }
                orders.setPayAmount(payAmount);
                orders.setCreateTime(LocalDateTime.now());
                orders.setUpdateTime(LocalDateTime.now());
                orders.setStatus(0);

                if (orders.getAddressId() != null) {
                    Address address = addressService.getById(orders.getAddressId());
                    orders.setAddressAddress(address.getAddress());
                    orders.setAddressInfo(address.getInfo());
                    orders.setAddressName(address.getName());
                    orders.setAddressPhone(address.getPhone());
                }

                // 循环生成单号，直到不重复 / 达到重试上限
                while (retryCount < MAX_RETRY) {
                    // 生成订单号
                    orderNo = DateUtil.format(new Date(), "yyyyMMddHHmmss") + RandomUtil.randomNumbers(6);
                    orders.setNo(orderNo);

                    // 尝试保存，捕获唯一索引冲突（单号重复）
                    try {
                        ordersService.save(orders);
                        // 保存成功：单号唯一，跳出循环
                        break;
                    } catch (Exception e) {
                        // 单号重复，清空ID继续重试
                        orders.setId(null);
                        retryCount++;
                    }
                }

                // 修改商品状态
                goods.setNumber(goods.getNumber() - orders.getNumber());
                goodsService.updateById(goods);
            }

        }
        // 编辑模式：id != null，直接更新，不重新生成单号
        else {
            // 编辑场景：订单号不允许修改，直接执行更新
            ordersService.updateById(orders);
        }

        return Result.success(orders);
    }

    @GetMapping("/user/{id}")
    public Result user(@PathVariable Integer id) {
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Orders::getSellerId, id);
        wrapper.isNotNull(Orders::getUserRate);
        wrapper.isNotNull(Orders::getUserReview);
        return Result.success(ordersService.list(wrapper));
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        return Result.success(ordersService.removeById(id));
    }

    @PostMapping("/del/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        return Result.success(ordersService.removeByIds(ids));
    }

    @GetMapping
    public Result findAll() {
        return Result.success(ordersService.list());
    }

    // 付款
    @GetMapping("/pay/{id}")
    public Result pay(@PathVariable Orders o1) {
        Orders orders = ordersService.getById(o1.getId());
        orders.setStatus(1);// 已支付
        orders.setPayType(o1.getPayType());// 设置付款方式
        ordersService.updateById(orders);
        return Result.success();
    }

    // 取消订单
    @Transactional
    @GetMapping("/cancel/{id}")
    public Result cancel(@PathVariable Integer id) {
        Orders orders = ordersService.getById(id);
        // 未支付
        if (orders.getStatus() == 0) {
            orders.setStatus(4);
            ordersService.updateById(orders);
        }
        // 已支付未完成
        else if (orders.getStatus() == 1 || orders.getStatus() == 2) {
            orders.setStatus(5);
            ordersService.updateById(orders);
        }
        // 已完成
        else {
            return Result.error("605", "商品已完成不可取消。");
        }

        // 恢复库存
        Goods goods = goodsService.getById(orders.getGoodsId());
        goods.setNumber(goods.getNumber() + orders.getNumber());
        goodsService.updateById(goods);

        if (orders.getUserCouponId() != null) {
            UserCoupon userCoupon = userCouponService.getById(orders.getUserCouponId());
            userCoupon.setStatus(1);
            LocalDateTime now = LocalDateTime.now();
            if (now.isBefore(userCoupon.getStartTime()) || now.isAfter(userCoupon.getEndTime())) {
                userCoupon.setStatus(3);// 不在使用时间内
            }
            userCouponService.updateById(userCoupon);
        }
        return Result.success();
    }

    // 待发货->待收货
    @GetMapping("/shipment/{id}")
    public Result shipment(@PathVariable Integer id) {
        Orders orders = ordersService.getById(id);
        orders.setStatus(2);
        ordersService.updateById(orders);
        return Result.success();
    }

    // 订单完成
    @GetMapping("/receipt/{id}")
    public Result receipt(@PathVariable Integer id) {
        Orders orders = ordersService.getById(id);
        orders.setStatus(3);
        ordersService.updateById(orders);
        return Result.success();
    }

    // 保存评价
    @PostMapping("/saveJudge")
    public Result saveJudge(@RequestBody Orders orders) {
        Orders old = ordersService.getById(orders.getId());
        old.setUserRate(orders.getUserRate());
        old.setUserReview(orders.getUserReview());
        ordersService.updateById(old);
        return Result.success(old);
    }

    @GetMapping("/{id}")
    public Result findOne(@PathVariable Integer id) {
        return Result.success(ordersService.getById(id));
    }

    // 通过商品找订单（1对多）
    @GetMapping("/usergoods/{id}")
    public Result findOrdersByGoodsId(@PathVariable Integer id) {
        LambdaQueryWrapper<Orders> queryWrapper = new LambdaQueryWrapper<>();
        // 先过滤条件，再排序
        queryWrapper.eq(Orders::getGoodsId, id);
        // 不等于 4-已取消,5-待退款,6-已退款
        queryWrapper.ne(Orders::getStatus, 4);
        queryWrapper.ne(Orders::getStatus, 5);
        queryWrapper.ne(Orders::getStatus, 6);

        // 传入 queryWrapper 进行查询
        List<Orders> orders = ordersService.list(queryWrapper);
        return Result.success(orders);
    }

    //买家/卖家筛选订单（订单号，订单）
    @GetMapping("/front/page")
    public Result findFrontPage(@RequestParam Integer pageNum,
            @RequestParam Integer pageSize,
            @RequestParam Integer status,//7-全部
            @RequestParam Integer flag,//0=买家，1=卖家
            @RequestParam(defaultValue = "") String no,
            @RequestParam(defaultValue = "") String goodsName) {

        LambdaQueryWrapper<Orders> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Orders::getId);

        //开启分类
        if (status != 7) {
            queryWrapper.eq(Orders::getStatus, status);
        }

        Account account = TokenUtils.getCurrentUser();

        //卖家：可见自己出售的产品
        if (flag == 1) {
            queryWrapper.eq(Orders::getSellerId, account.getId());
        }
        //买家：可见自己购买的产品
        else if (flag == 0) {
            queryWrapper.eq(Orders::getUserId, account.getId());
        }

        //订单号查询
        if (StrUtil.isNotBlank(no)) {
            queryWrapper.like(Orders::getNo, no);
        }
        if (StrUtil.isNotBlank(goodsName)) {
            queryWrapper.like(Orders::getGoodsName, goodsName);
        }
        return Result.success(ordersService.page(new Page<>(pageNum, pageSize), queryWrapper));
    }

    //分页查询全部订单
    @GetMapping("/page")
    public Result findPage(@RequestParam Integer pageNum,
            @RequestParam Integer pageSize,
            @RequestParam(defaultValue = "") String keyword) {
        LambdaQueryWrapper<Orders> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Orders::getUpdateTime);

        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.like(Orders::getNo, keyword);
        }
        return Result.success(ordersService.page(new Page<>(pageNum, pageSize), queryWrapper));
    }

}
