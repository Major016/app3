package cn.caijiajia.textengine.config.configbean;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 本地缓存配置类
 *
 * @author yaosongbing
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CacheConfig {


    /**
     * 接入方信息缓存配置
     */
    private CacheBizConfDate accessorCacheConf = CacheBizConfDate.builder()
            .expireTime(720)
            .maximumSize(100)
            .isLoadCache(Boolean.TRUE)
            .build();


    /**
     * 接入方机器人授权信息缓存配置
     */
    private CacheBizConfDate accessorAuthCacheConf = CacheBizConfDate.builder()
            .expireTime(720)
            .maximumSize(100)
            .isLoadCache(Boolean.TRUE)
            .build();


    /**
     * 机器人信息缓存配置
     */
    private CacheBizConfDate robotCacheConf = CacheBizConfDate.builder()
            .expireTime(720)
            .maximumSize(100)
            .isLoadCache(Boolean.TRUE)
            .build();


    /**
     * 上下文信息缓存配置
     */
    private CacheBizConfDate contentCacheConf = CacheBizConfDate.builder()
            .expireTime(10)
            .maximumSize(2000)
            .isLoadCache(Boolean.TRUE)
            .build();


    /**
     * 本地缓存业务配置
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class CacheBizConfDate {

        /**
         * 过期时间:分钟
         */
        private Integer expireTime;


        /**
         * 最大缓存数量
         */
        private Integer maximumSize;


        /**
         * 是否加载缓存
         */
        private Boolean isLoadCache;
    }

}
