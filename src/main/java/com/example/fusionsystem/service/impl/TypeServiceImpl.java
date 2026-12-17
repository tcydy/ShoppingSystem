package com.example.fusionsystem.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.fusionsystem.enity.Goods;
import com.example.fusionsystem.enity.Type;
import com.example.fusionsystem.mapper.TypeMapper;
import com.example.fusionsystem.service.ITypeService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

@Service
public class TypeServiceImpl extends ServiceImpl<TypeMapper, Type> implements ITypeService {

    private final TypeMapper typeMapper;

    TypeServiceImpl(TypeMapper typeMapper) {
        this.typeMapper = typeMapper;
    }

    @Override
    public List<Type> findAllHot() {
        List<Type> list = typeMapper.findAllHot();
        return list;
    }

}
