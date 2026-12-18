package com.example.fusionsystem.service.command;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.fusionsystem.enity.Goods;
import com.example.fusionsystem.enity.Orders;
import com.example.fusionsystem.enity.UserCoupon;
import com.example.fusionsystem.exception.ServiceException;
import com.example.fusionsystem.service.IGoodsService;
import com.example.fusionsystem.service.IOrdersService;
import com.example.fusionsystem.service.IUserCouponService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class OrderReceiver {

    @Resource
    private IOrdersService ordersService;

    @Resource
    private IGoodsService goodsService;

    @Resource
    private IUserCouponService userCouponService;

    public void changeStatus(Orders order, int status) {
        order.setStatus(status);
        order.setUpdateTime(LocalDateTime.now());
        ordersService.updateById(order);
    }

    public void deductStock(Orders order) {
        Goods goods = goodsService.getById(order.getGoodsId());
        if (goods == null) {
            throw new ServiceException("605", "商品不存在");
        }
        if (goods.getNumber() < order.getNumber()) {
            throw new ServiceException("605", "库存不足，无法恢复该订单");
        }
        goods.setNumber(goods.getNumber() - order.getNumber());
        goodsService.updateById(goods);
    }

    public void restoreStock(Orders order) {
        Goods goods = goodsService.getById(order.getGoodsId());
        if (goods == null) {
            return;
        }
        goods.setNumber(goods.getNumber() + order.getNumber());
        goodsService.updateById(goods);
    }

    /** 取消订单时把券退回成可用，过期的标记为已失效 */
    public void releaseCoupon(Orders order) {
        if (order.getUserCouponId() == null) {
            return;
        }
        UserCoupon userCoupon = userCouponService.getById(order.getUserCouponId());
        if (userCoupon == null) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        boolean valid = !now.isBefore(userCoupon.getStartTime()) && !now.isAfter(userCoupon.getEndTime());
        userCoupon.setStatus(valid ? 1 : 3);
        userCouponService.updateById(userCoupon);
    }

    /** 撤销取消订单时要重新占用券，失效则整个撤销失败 */
    public void occupyCoupon(Orders order) {
        if (order.getUserCouponId() == null) {
            return;
        }
        UserCoupon userCoupon = userCouponService.getById(order.getUserCouponId());
        if (userCoupon == null) {
            throw new ServiceException("605", "优惠券不存在，无法撤销该订单");
        }
        LocalDateTime now = LocalDateTime.now();
        boolean valid = !now.isBefore(userCoupon.getStartTime()) && !now.isAfter(userCoupon.getEndTime());
        if (userCoupon.getStatus() != 1 || !valid) {
            throw new ServiceException("605", "优惠券已失效，无法撤销该订单");
        }
        userCoupon.setStatus(2);
        userCouponService.updateById(userCoupon);
    }

    /** MyBatis-Plus 的 updateById 会忽略 null，清空字段必须用 UpdateWrapper */
    public void clearPayInfo(Integer orderId) {
        ordersService.update(new LambdaUpdateWrapper<Orders>()
                .eq(Orders::getId, orderId)
                .set(Orders::getPayType, null)
                .set(Orders::getPayTime, null));
    }

    public void clearExpressNo(Integer orderId) {
        ordersService.update(new LambdaUpdateWrapper<Orders>()
                .eq(Orders::getId, orderId)
                .set(Orders::getExpressNo, null));
    }
}
