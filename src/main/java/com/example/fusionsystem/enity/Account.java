package com.example.fusionsystem.enity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/*
实体类
* */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Account {

    @TableId(type = IdType.AUTO)
    private Integer id;
    private String username;
    private String password;
    private String nickname;
    private String avatarUrl;

    @TableField(exist = false)
    private Role role;

    @TableField(exist = false)
    private String newPassword;

    @TableField(exist = false)
    private String token;

    public static enum Role {
        ROLE_USER, // 买家
        ROLE_SELLER, // 商家
        ROLE_ADMIN // 管理员
    }
}
