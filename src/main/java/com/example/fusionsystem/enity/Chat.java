package com.example.fusionsystem.enity;


import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/*
实体类
* */
@Data
@NoArgsConstructor 
@AllArgsConstructor 
@TableName(value="chat")
public class Chat {

    /** 身份：0-买家（sys_user） */
    public static final int ROLE_BUYER = 0;
    /** 身份：1-商家（sys_seller） */
    public static final int ROLE_SELLER = 1;
    /** 身份：2-管理员（sys_admin） */
    public static final int ROLE_ADMIN = 2;

    @TableId(type = IdType.AUTO)
    private Integer id;
    private String text;
    private String type;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime time;

    private Integer fromUserId;
    /** 发送方身份：0-买家 1-商家 2-管理员 */
    private Integer fromUserRole;

    private Integer toUserId;
    /** 接收方身份：0-买家 1-商家 2-管理员 */
    private Integer toUserRole;

    private Boolean isRead;

    /**
     * 把登录态里的 Account.Role 枚举转成表里的 int 身份值。
     * userId 在三张账号表里各自自增，必须配合 role 才能唯一定位一个"人"。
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

    /** role 对应的账号表，排查问题时用 */
    public static String tableOf(Integer role) {
        if (role == null) {
            return "sys_user";
        }
        switch (role) {
            case ROLE_SELLER:
                return "sys_seller";
            case ROLE_ADMIN:
                return "sys_admin";
            default:
                return "sys_user";
        }
    }

    /** 参与方唯一键，形如 "1:1"，用于会话聚合时区分同号的买家与商家 */
    public static String keyOf(Integer userId, Integer role) {
        return (role == null ? ROLE_BUYER : role) + ":" + userId;
    }
}
