package com.example.fusionsystem.enity;

import java.time.LocalDateTime;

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
@TableName(value="notice")
public class Notice {

    @TableId(value="id",type= IdType.AUTO)
    private Integer id;

    private String name;
    private String info;
    private LocalDateTime time;

}
