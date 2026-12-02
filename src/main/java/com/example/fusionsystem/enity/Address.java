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
@TableName(value="address")
public class Address {

    @TableId(value="id",type= IdType.AUTO)
    private Integer id;

    private String name;
    private String address;
    private String info;
    private String phone;
    private Integer userId;

}
