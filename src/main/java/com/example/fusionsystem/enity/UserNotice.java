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

    /** 身份：0-买家（sys_user） */
    public static final int ROLE_BUYER = 0;
    /** 身份：1-商家（sys_seller） */
    public static final int ROLE_SELLER = 1;
    /** 身份：2-管理员（sys_admin） */
    public static final int ROLE_ADMIN = 2;

    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer userId;
    private Integer role;//0-买家 1-商家 2-管理员
    private Integer type; // 0=订单 / 1=系统
    private String title; //标题
    private String content; //内容
    private Integer orderId; //相关订单id
    private String orderNo; //相关订单号
    private Boolean isRead;   //是否已阅 tinyint(1) 自动映射

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    /**
     * 把登录态里的 Account.Role 枚举转成表里的 int 身份值。
     * userId 在不同表里各自自增，必须配合 role 才能唯一定位一个"人"。
     */
    public static int codeOf(Account.Role role) {
        if (role == null) {
            return ROLE_BUYER;
        }
        switch (role) {
            case ROLE_SELLER:
                return ROLE_SELLER;
            case ROLE_ADMIN:
                return ROLE_ADMIN;
            case ROLE_USER:
            default:
                return ROLE_BUYER;
        }
    }
}
