package com.example.fusionsystem.enity;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// 订单实体类
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("orders")
public class Orders {

    // 主键ID
    @TableId(type = IdType.AUTO)
    private Integer id;

    // 订单编号(唯一流水号，如时间戳+随机数)
    private String no;

    // 商品ID
    private Integer goodsId;

    // 商品名称快照
    private String goodsName;

    // 商品图片快照
    private String goodsImg;

    // 购买时的单价
    private BigDecimal goodsPrice;

    // 卖家用户ID(冗余自goods表，方便卖家查单)
    private Integer sellerId;

    //卖家昵称
    @TableField(exist = false)
    private String sellerNickname;

    //卖家头像
    @TableField(exist = false)
    private String sellerAvatarUrl;

    // 买家用户ID
    private Integer userId;

    //买家昵称
    @TableField(exist = false)
    private String userNickname;

    //买家头像
    @TableField(exist = false)
    private String userAvatarUrl;

    // 购买数量
    private Integer number;

    // 商品总价(单价*数量)
    private BigDecimal totalAmount;

    // 运费
    private BigDecimal shipPrice;

    // 使用的用户优惠券ID(关联user_coupon表)
    private Integer userCouponId;

    // 实付金额(总价+运费-优惠)
    private BigDecimal payAmount;

    // 收货人姓名
    private String addressName;

    // 收货人电话
    private String addressPhone;

    // 收货地址
    private String addressAddress;

    // 地址信息（数据库无备注，推测为地址ID或状态）
    private String addressInfo;

    // 订单状态：0-待付款, 1-待发货, 2-待收货, 3-已完成, 4-已取消,5-待退款,6-已退款
    private Integer status;

    // 支付方式(如：0=WECHAT, 1=ALIPAY，2=银行卡)
    private Integer payType;

    // 支付时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime payTime;

    // 快递单号
    private String expressNo;

    // 买家评分
    private Integer userRate;

    // 买家评论
    private String userReview;

    // 下单时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    // 更新时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private Integer addressId;
}
