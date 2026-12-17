package com.example.fusionsystem.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.fusionsystem.enity.Type;

public interface ITypeService extends IService<Type> {

    List<Type> findAllHot();

}
