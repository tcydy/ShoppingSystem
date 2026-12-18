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
@TableName("order_log")
public class OrderLog {

    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer orderId;
    private String orderNo;
    private String action;
    private String actionName;
    private Integer beforeStatus;
    private Integer afterStatus;
    private Integer operatorId;
    private String operatorRole;
    private String remark;
    private Boolean undone;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;
}
