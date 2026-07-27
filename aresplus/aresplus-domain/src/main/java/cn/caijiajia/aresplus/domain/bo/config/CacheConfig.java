package cn.caijiajia.aresplus.domain.bo.config;

import lombok.Data;

import java.io.Serializable;
import java.util.concurrent.TimeUnit;

/**
 * CacheConfig
 *
 * @author shijianpeng
 */
@Data
public class CacheConfig implements Serializable {
    private static final long serialVersionUID = -8588255616953722508L;
    /**
     * 缓存key
     */
    private final String key;
    /**
     * 过期时间
     */
    private final Long expire;
    /**
     * 过期时间单位
     */
    private final TimeUnit timeUnit;
    /**
     * 描述
     */
    private final String desc;
}
