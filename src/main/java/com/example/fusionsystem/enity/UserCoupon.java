package com.example.fusionsystem.enity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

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
    private Integer id;

    // 领取该券的用户ID
    private Integer userId;

    // 关联的优惠券模板ID
    private Integer couponId;

    // 状态：0-未领取(极少用), 1-已领取未使用, 2-已使用, 3-已过期
    private Integer status;

    // 有效期开始时间
    private LocalDateTime startTime;

    // 有效期结束时间
    private LocalDateTime endTime;

    // 领取时间
    private LocalDateTime createTime;
}