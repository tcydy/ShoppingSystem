package com.example.fusionsystem.enity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户优惠券实例表
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("user_coupon")
public class UserCoupon{
    // 主键ID
    @TableId(type = IdType.AUTO)
    private Integer id;

    // 领取该券的用户ID
    private Integer userId;

    // 关联的优惠券模板ID
    private Integer couponId;

    // 券名称
    @TableField(exist = false)
    private String couponName;

    // 券类型：1-满减券，2-折扣券，3-无门槛代金券
    @TableField(exist = false)
    private Integer couponType;

    // 面额（满减填具体金额如10；折扣填0.85代表85折）
    @TableField(exist = false)
    private BigDecimal couponAmount;

    // 使用门槛（如满100可用，无门槛填0）
    @TableField(exist = false)
    private BigDecimal couponThreshold;

    // 状态：0-未到使用时间, 1-已领取未使用, 2-已使用, 3-已过期
    private Integer status;

    // 有效期开始时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime startTime;

    // 有效期结束时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime endTime;

    // 领取时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;
}