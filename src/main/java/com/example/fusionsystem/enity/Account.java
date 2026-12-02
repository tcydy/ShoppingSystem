package com.example.fusionsystem.enity;

import com.baomidou.mybatisplus.annotation.TableField;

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
    private Integer id;
    private String username;
    private String password;
    private String nickname;
    private String avatarUrl;

    @TableField(exist=false)
    private String role;

    @TableField(exist=false)
    private  String newPassword;

    @TableField(exist=false)
    private  String token;
}
