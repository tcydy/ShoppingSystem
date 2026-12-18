package com.example.fusionsystem.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.List;

@Configuration
@EnableCaching
public class CacheConfig {

    /** 商品详情缓存名 */
    public static final String GOODS_DETAIL = "goods";

    /** 热门列表缓存名 */
    public static final String GOODS_HOT = "goodsHot";

    @Bean
    public CacheManager cacheManager() {
        SimpleCacheManager manager = new SimpleCacheManager();
        manager.setCaches(List.of(
                buildCache(GOODS_DETAIL, 500, Duration.ofMinutes(10)),
                buildCache(GOODS_HOT, 20, Duration.ofSeconds(60))
        ));
        return manager;
    }

    private CaffeineCache buildCache(String name, long maxSize, Duration ttl) {
        return new CaffeineCache(name, Caffeine.newBuilder()
                .maximumSize(maxSize)
                .expireAfterWrite(ttl)
                .recordStats()          // 打开统计，后面要读命中率
                .build());
    }
}
