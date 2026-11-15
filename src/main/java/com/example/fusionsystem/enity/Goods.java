package com.example.fusionsystem.enity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName(value="goods")
public class Goods {
    @TableId(value="id",type= IdType.AUTO)
    private  Integer id;
    private String name;
    private String img;
    private String imgList;    
    private Integer typeId;     
    private BigDecimal price;
    private BigDecimal rePrice; 
    private String content;
    private String place;
    private String shipment;
    private Integer userId;     
    private Integer num;
    private String status;
    private String quality;
    private String date;

    @TableField(exist = false)
    private Boolean isCollected; 
}