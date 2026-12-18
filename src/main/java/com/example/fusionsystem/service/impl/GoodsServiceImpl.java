package com.example.fusionsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.fusionsystem.config.CacheConfig;
import com.example.fusionsystem.config.GoodsCacheHelper;
import com.example.fusionsystem.enity.Goods;
import com.example.fusionsystem.mapper.GoodsMapper;
import com.example.fusionsystem.service.IGoodsService;
import jakarta.annotation.Resource;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.util.List;

@Service
public class GoodsServiceImpl extends ServiceImpl<GoodsMapper, Goods> implements IGoodsService {

    @Resource
    private GoodsCacheHelper goodsCacheHelper;

    /** 商品详情走缓存；sync=true 保证同一个 key 并发时只有一个线程查库 */
    @Override
    @Cacheable(value = CacheConfig.GOODS_DETAIL, key = "#id", sync = true)
    public Goods getById(Serializable id) {
        return super.getById(id);
    }

    /** 热门列表走缓存，TTL 60 秒，靠自然过期实现弱一致 */
    @Override
    @Cacheable(value = CacheConfig.GOODS_HOT, key = "#limit", sync = true)
    public List<Goods> listHot(int limit) {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Goods::getPageView);
        wrapper.last("limit " + limit);
        return this.list(wrapper);
    }

    /**
     * 原子改库存：delta > 0 归还，delta < 0 扣减。
     * 扣减时带 number >= need 条件，影响行数为 0 就说明库存不足。
     */
    @Override
    public boolean changeStock(Integer goodsId, int delta) {
        boolean success;
        if (delta >= 0) {
            success = this.update(new LambdaUpdateWrapper<Goods>()
                    .eq(Goods::getId, goodsId)
                    .setSql("number = number + " + delta));
        } else {
            int need = -delta;
            success = this.update(new LambdaUpdateWrapper<Goods>()
                    .eq(Goods::getId, goodsId)
                    .ge(Goods::getNumber, need)
                    .setSql("number = number - " + need));
        }
        // 库存一变，详情缓存立刻失效
        goodsCacheHelper.evict(goodsId);
        return success;
    }
}
