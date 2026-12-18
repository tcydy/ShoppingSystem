package com.example.fusionsystem.config;

import com.github.benmanes.caffeine.cache.stats.CacheStats;
import jakarta.annotation.Resource;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class GoodsCacheHelper {

    @Resource
    private CacheManager cacheManager;

    /** 只清一件商品的详情缓存 */
    public void evict(Integer goodsId) {
        if (goodsId == null) {
            evictAll();
            return;
        }
        Cache cache = cacheManager.getCache(CacheConfig.GOODS_DETAIL);
        if (cache != null) {
            cache.evict(goodsId);
        }
    }

    /** 清空商品相关全部缓存（改价、改名、上下架都会影响列表） */
    public void evictAll() {
        for (String name : List.of(CacheConfig.GOODS_DETAIL, CacheConfig.GOODS_HOT)) {
            Cache cache = cacheManager.getCache(name);
            if (cache != null) {
                cache.clear();
            }
        }
    }

    /** 给 /goods/cache/stats 用的统计信息 */
    public Map<String, Object> stats() {
        Map<String, Object> result = new LinkedHashMap<>();
        for (String name : List.of(CacheConfig.GOODS_DETAIL, CacheConfig.GOODS_HOT)) {
            Cache cache = cacheManager.getCache(name);
            if (cache instanceof CaffeineCache caffeineCache) {
                com.github.benmanes.caffeine.cache.Cache<Object, Object> native1 =
                        caffeineCache.getNativeCache();
                CacheStats stats = native1.stats();
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("size", native1.estimatedSize());
                item.put("hitCount", stats.hitCount());
                item.put("missCount", stats.missCount());
                item.put("hitRate", String.format("%.2f%%", stats.hitRate() * 100));
                result.put(name, item);
            }
        }
        return result;
    }
}
