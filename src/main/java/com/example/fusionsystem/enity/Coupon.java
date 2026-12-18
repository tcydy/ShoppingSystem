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
 * 优惠券模板表
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("coupon")
public class Coupon{

    // 主键ID
    @TableId(type = IdType.AUTO)
    private Integer id;

    // 券名称（如：新人满减券）
    private String name;

    // 券类型：1-满减券，2-折扣券，3-无门槛代金券
    private Integer type;

    // 面额（满减填具体金额如10；折扣填0.85代表85折）
    private BigDecimal amount;

    // 使用门槛（如满100可用，无门槛填0）
    private BigDecimal threshold;

    // 剩余库存（领一张减1，防止超发）
    private Integer remainCount;

    // 创建时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

}