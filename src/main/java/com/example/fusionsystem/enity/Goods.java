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

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "goods")
public class Goods {

    // id
    @TableId(type = IdType.AUTO)
    private Integer id;

    // 商品名称
    private String name;

    // 商品详情信息
    private String content;

    // 商品图
    private String img;

    // 商品多图
    private String imgList;

    // 分类id
    private Integer typeId;

    // 分类名字
    @TableField(exist = false)
    private String typeName;

    // 价格
    private BigDecimal price;

    // 原来价格
    private BigDecimal rePrice;

    // 地点
    private String place;

    // 发货设置（0-包邮，1-邮费）
    private Integer shipment;

    // 邮费价格
    private BigDecimal shipPrice;

    // 发布商家id
    private Integer sellerId;

    //发布商家名字
    @TableField(exist = false)
    private String sellerNickname;

    // 浏览量
    private Integer pageView;

    // 商品状态（0-上架，1-下架）
    private Integer status;

    // 商品数量
    private Integer number;

    // 发布日期
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;
}