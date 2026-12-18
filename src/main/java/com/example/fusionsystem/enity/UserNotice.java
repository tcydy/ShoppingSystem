package com.example.fusionsystem.enity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("user_notice")
public class UserNotice {

    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer userId;
    private Integer type; // 0=订单 / 1=系统
    private String title; //标题
    private String content; //内容
    private Integer orderId; //相关订单id
    private String orderNo; //相关订单号
    private Boolean isRead;   //是否已阅 tinyint(1) 自动映射

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;
}