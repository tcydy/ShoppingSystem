package com.example.fusionsystem.controller;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.fusionsystem.common.PageResult;
import com.example.fusionsystem.common.Result;
import com.example.fusionsystem.enity.Account;
import com.example.fusionsystem.enity.Address;
import com.example.fusionsystem.enity.Coupon;
import com.example.fusionsystem.enity.Goods;
import com.example.fusionsystem.enity.OrderLog;
import com.example.fusionsystem.enity.Orders;
import com.example.fusionsystem.enity.Seller;
import com.example.fusionsystem.enity.User;
import com.example.fusionsystem.enity.UserCoupon;
import com.example.fusionsystem.service.IAddressService;
import com.example.fusionsystem.service.ICouponService;
import com.example.fusionsystem.service.IGoodsService;
import com.example.fusionsystem.service.IOrderLogService;
import com.example.fusionsystem.service.IOrdersService;
import com.example.fusionsystem.service.ISellerService;
import com.example.fusionsystem.service.IUserCouponService;
import com.example.fusionsystem.service.IUserNoticeService;
import com.example.fusionsystem.service.IUserService;
import com.example.fusionsystem.service.command.OrderCommand;
import com.example.fusionsystem.service.command.OrderCommandFactory;
import com.example.fusionsystem.service.command.OrderCommandInvoker;
import com.example.fusionsystem.service.strategy.CouponDiscountStrategy;
import com.example.fusionsystem.service.strategy.CouponStrategyFactory;
import com.example.fusionsystem.utils.TokenUtils;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

/*前端控制器*/
@Slf4j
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

    @Resource
    private CouponStrategyFactory couponStrategyFactory;

    @Resource
    private IUserNoticeService userNoticeService;

    @Resource
    private IOrderLogService orderLogService;
    
    @Resource
    private ISellerService sellerService;

    @Resource
    private IUserService UserService;

    @Resource
    private OrderCommandFactory orderCommandFactory;

    @Resource
    private OrderCommandInvoker orderCommandInvoker;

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
                orders.setShipPrice(goods.getShipPrice());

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
                        // 优惠卷存在且可使用
                        if (coupon != null && userCoupon.getStatus() == 1) {
                            // 优惠券未在可使用时期
                            if (!now.isBefore(userCoupon.getStartTime()) && !now.isAfter(userCoupon.getEndTime())) {
                                CouponDiscountStrategy strategy = couponStrategyFactory.get(coupon.getType());
                                if (strategy != null) {
                                    // 先计算折扣再加上运费
                                    BigDecimal discounted = strategy.apply(totalAmount, coupon);
                                    payAmount = discounted.add(orders.getShipPrice());
                                    userCoupon.setStatus(2);
                                }
                            }
                            // 设置优惠券为正确状态
                            else {
                                userCoupon.setStatus(3);
                            }
                        }
                        userCouponService.updateById(userCoupon);
                        if (payAmount.compareTo(BigDecimal.ZERO) < 0)
                            payAmount = BigDecimal.ZERO;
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
                    // 判断no是否重复
                    Orders o1 = ordersService.getByNo(orderNo);
                    // no不重复就保存
                    if (o1 == null) {
                        orders.setNo(orderNo);
                        ordersService.save(orders);
                        break;
                    }
                    orders.setId(null);
                    retryCount++;
                }
                if (retryCount == MAX_RETRY && orders.getId() == null) {
                    // 事务回滚并报错
                    throw new RuntimeException("订单号生成失败，请重试");
                }

                // 修改商品状态
                goods.setNumber(goods.getNumber() - orders.getNumber());
                goodsService.updateById(goods);

                Account current = TokenUtils.getCurrentUser();
                orderCommandInvoker.execute(orderCommandFactory.create("CREATE", orders,
                        current.getId(), current.getRole().name(), null, null, "下单"));
                notifyOrder(orders, "已创建");
            }

        }
        // 编辑模式：id != null，直接更新，不重新生成单号
        else {
            // 编辑场景：订单号不允许修改，直接执行更新
            ordersService.updateById(orders);
        }
        return Result.success(orders);
    }

    // 根据商家筛选买家评价
    @GetMapping("/seller/{id}")
    public Result seller(@PathVariable Integer id) {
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

    // 付款
    @GetMapping("/pay")
    public Result pay(@RequestBody Orders o1) {
        Orders orders = ordersService.getById(o1.getId());
        if (o1 == null) {
            return Result.error("605", "订单不存在");
        }

        Account current = TokenUtils.getCurrentUser();
        OrderCommand command = orderCommandFactory.create("PAY", orders, current.getId(),
                current.getRole().name(), o1.getPayType(), null, null);
        OrderLog log = orderCommandInvoker.execute(command);

        notifyOrder(orders, "已支付");
        return Result.success(log);
    }

    // 取消订单
    @GetMapping("/cancel/{id}")
    public Result cancel(@PathVariable Integer id) {
        Orders order = ordersService.getById(id);
        if (order == null) {
            return Result.error("605", "订单不存在");
        }
        Account current = TokenUtils.getCurrentUser();
        OrderCommand command = orderCommandFactory.create("CANCEL", order, current.getId(),
                current.getRole().name(), null, null, "取消订单");
        OrderLog log = orderCommandInvoker.execute(command);
        notifyOrder(order, "已取消");
        return Result.success(log);
    }

    // 待发货->待收货
    @GetMapping("/shipment")
    public Result shipment(@RequestBody Orders o1) {
        Orders orders = ordersService.getById(o1.getId());
        orders.setExpressNo(o1.getExpressNo());//设置快递单号

        if (orders == null) {
            return Result.error("605", "订单不存在");
        }
        Account current = TokenUtils.getCurrentUser();
        OrderCommand command = orderCommandFactory.create("SHIP", orders, current.getId(),
                current.getRole().name(), null, orders.getExpressNo(), "发货");
        OrderLog log = orderCommandInvoker.execute(command);

        notifyOrder(orders, "已发货");
        return Result.success();
    }

    // 订单完成
    @GetMapping("/receipt/{id}")
    public Result receipt(@PathVariable Integer id) {
        Orders order = ordersService.getById(id);
        if (order == null) {
            return Result.error("605", "订单不存在");
        }
        Account current = TokenUtils.getCurrentUser();
        OrderCommand command = orderCommandFactory.create("RECEIPT", order, current.getId(),
                current.getRole().name(), null, null, "确认收货");
        OrderLog log = orderCommandInvoker.execute(command);
        notifyOrder(order, "已收货");
        return Result.success(log);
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
        Orders orders = ordersService.getById(id);

        Seller seller = sellerService.getById(orders.getSellerId());
        orders.setSellerNickname(seller.getNickname());
        orders.setSellerAvatarUrl(seller.getAvatarUrl());

        User user = userService.getById(orders.getUserId());
        orders.setUserNickname(user.getNickname());
        orders.setUserAvatarUrl(user.getAvatarUrl());
        return Result.success(orders);
    }

    @GetMapping
    public Result findAll() {
        return Result.success(ordersService.list());
    }

    // 分页查询（筛选条件：订单状态，买家/卖家/全部，商品id）
    @GetMapping("/findPage")
    public Result findPage(@RequestParam Integer pageNum,
            @RequestParam Integer pageSize,
            @RequestParam(defaultValue = "") Integer status, // 不传是全部
            @RequestParam(defaultValue = "") Integer flag, // 0=买家，1=卖家，不传是全部
            @RequestParam(defaultValue = "") String no,
            @RequestParam(defaultValue = "") String goodsName,
            @RequestParam(defaultValue = "") Integer goodsId, // 用于评价（传商品id就不要传除userRate,pageNum，pageSize以外的其它参数）
            @RequestParam(defaultValue = "") Integer userRate// 筛选评分
    ) {
        log.info("分页查询：{},{},{},{},{},{},{},{}", pageNum, pageSize, status, flag, no, goodsName, goodsId,
                userRate);
        PageResult<Orders> pageResult = ordersService.findPage(pageNum, pageSize, status, flag, no, goodsName, goodsId,
                userRate);
        return Result.success(pageResult);
    }

    private void notifyOrder(Orders orders, String action) {
        if (orders == null) {
            return;
        }
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    userNoticeService.pushOrderNotice(orders, action);
                }
            });
        } else {
            userNoticeService.pushOrderNotice(orders, action);
        }
    }

}
