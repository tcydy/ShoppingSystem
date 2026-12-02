package com.example.fusionsystem.enity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


/*
实体类
* */
@Data
@NoArgsConstructor 
@AllArgsConstructor 
@TableName(value="sys_user")
public class User extends Account {

    @TableId(value="id",type= IdType.AUTO)
    private Integer id;
    
    private String username;
    private String password;
    private String nickname;
    private String avatarUrl;

}
