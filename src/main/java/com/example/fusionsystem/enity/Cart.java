package com.example.fusionsystem.enity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

//购物车实体类
@Data
@AllArgsConstructor
@NoArgsConstructor 
public class Cart {


    // 主键ID
    @TableId(type = IdType.AUTO)
    private Integer id;

    // 所属用户ID
    private Integer userId;

    // 用户名称
    @TableField(exist = false)
    private String userNickname;

    // 商品ID
    private Integer goodsId;

    //商品名称
    @TableField(exist = false)
    private String goodsName;

    @TableField(exist = false)
    private BigDecimal goodsPrice;

    @TableField(exist = false)
    private String goodsImg;

    // 购买数量
    private Integer number;

    // 是否选中：t-已选中(默认), f-未选中
    private Boolean checked;

    // 加入购物车时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    // 最后更新时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;
}