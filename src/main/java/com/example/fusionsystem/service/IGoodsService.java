package com.example.fusionsystem.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.fusionsystem.enity.Goods;

public interface IGoodsService extends IService<Goods> {

    /** 热门列表走缓存，TTL 60 秒，靠自然过期实现弱一致 */
    List<Goods> listHot(int limit);

    /**
     * 原子改库存：delta > 0 归还，delta < 0 扣减。
     * 扣减时带 number >= need 条件，影响行数为 0 就说明库存不足。
     */
    boolean changeStock(Integer goodsId, int delta);
}
