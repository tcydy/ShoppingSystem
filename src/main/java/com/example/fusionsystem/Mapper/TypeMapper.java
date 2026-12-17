package com.example.fusionsystem.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.fusionsystem.enity.Type;

@Mapper
public interface TypeMapper extends BaseMapper<Type> {

    List<Type> findAllHot();
}
