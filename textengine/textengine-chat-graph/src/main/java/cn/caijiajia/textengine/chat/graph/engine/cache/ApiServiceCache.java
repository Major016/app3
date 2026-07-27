package cn.caijiajia.textengine.chat.graph.engine.cache;

import cn.caijiajia.textengine.chat.graph.admin.dto.ApiServiceConfigDTO;
import cn.caijiajia.textengine.chat.graph.admin.service.ApiServiceQueryService;
import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.config.FlowConfigs;
import cn.caijiajia.textengine.chat.graph.config.configbean.ChatGraphCacheConfig;
import cn.caijiajia.textengine.chat.graph.dao.pojo.ApiService;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.concurrent.TimeUnit;

/**
 * API 服务配置缓存，管理服务配置的本地缓存与 YAML 解析。
 * <p>
 * 使用 Caffeine 实现缓存：serviceCode → {@link ApiServiceConfigEntry}，
 * 缓存中完成 YAML configContent 的解析，避免每次调用都查库和重新解析。
 * 缓存过期时间与最大条数由配置中心 {@link FlowConfigs} 下发。
 *
 * @author AI
 * @since 2026-05-18
 */
@Component
public class ApiServiceCache {

    private static final Logger log = LoggerFactory.getLogger(ApiServiceCache.class);

    /** API 服务配置查询服务 */
    @Autowired
    private ApiServiceQueryService apiServiceQueryService;

    /** 配置中心 */
    @Autowired
    private FlowConfigs flowConfigs;

    /** 服务配置缓存: serviceCode -> ApiServiceConfigEntry */
    private Cache<String, ApiServiceConfigEntry> serviceConfigCache;

    /**
     * 初始化 Caffeine 缓存，读取配置中心的过期时间和最大条数。
     */
    @PostConstruct
    public void init() {
        ChatGraphCacheConfig cacheConfig = flowConfigs.getChatGraphCacheConfig();

        int expireMinutes = cacheConfig.getFlowVersionListCacheConf().getExpireMinutes();
        int maximumSize = cacheConfig.getFlowVersionListCacheConf().getMaximumSize();

        serviceConfigCache = Caffeine.newBuilder()
                .maximumSize(maximumSize)
                .expireAfterWrite(expireMinutes, TimeUnit.MINUTES)
                .recordStats()
                .build();

        log.info("ApiServiceCache 初始化完成, expire={}min, maxSize={}", expireMinutes, maximumSize);
    }

    /**
     * 根据服务编码获取服务配置条目（含解析后的 YAML 配置与实体信息）。
     * <p>
     * 优先从缓存获取，未命中则查询数据库并解析 YAML 后写入缓存。
     *
     * @param serviceCode 服务编码
     * @return 服务配置条目，不存在返回 null
     */
    public ApiServiceConfigEntry getConfigEntry(String serviceCode) {
        return serviceConfigCache.get(serviceCode, key -> {
            ApiService apiService = apiServiceQueryService.getByServiceCode(key);
            if (apiService == null) {
                return null;
            }

            ApiServiceConfigDTO configDTO = null;
            if (apiService.getConfigContent() != null && !apiService.getConfigContent().isEmpty()) {
                configDTO = apiServiceQueryService.parseConfig(apiService.getConfigContent());
            }

            int retry = apiService.getRetry() != null && apiService.getRetry() >= 0
                    ? apiService.getRetry() : Constants.API_DEFAULT_RETRY;
            int timeoutMs = apiService.getTimeoutMs() != null && apiService.getTimeoutMs() > 0
                    ? apiService.getTimeoutMs() : Constants.API_DEFAULT_TIMEOUT_MS;

            log.info("加载 API 服务配置, serviceCode={}, retry={}, timeoutMs={}", key, retry, timeoutMs);
            return ApiServiceConfigEntry.builder()
                    .apiService(apiService)
                    .configDTO(configDTO)
                    .retry(retry)
                    .timeoutMs(timeoutMs)
                    .build();
        });
    }

    /**
     * 根据服务编码获取解析后的 YAML 配置。
     *
     * @param serviceCode 服务编码
     * @return 解析后的配置 DTO，不存在返回 null
     */
    public ApiServiceConfigDTO getConfigDTO(String serviceCode) {
        ApiServiceConfigEntry entry = getConfigEntry(serviceCode);
        return entry != null ? entry.getConfigDTO() : null;
    }

    /**
     * 根据服务编码获取重试次数。
     *
     * @param serviceCode 服务编码
     * @return 重试次数，不存在时返回默认值 {@link Constants#API_DEFAULT_RETRY}
     */
    public int getRetryCount(String serviceCode) {
        ApiServiceConfigEntry entry = getConfigEntry(serviceCode);
        return entry != null ? entry.getRetry() : Constants.API_DEFAULT_RETRY;
    }

    /**
     * 根据服务编码获取超时时间（毫秒）。
     *
     * @param serviceCode 服务编码
     * @return 超时时间，不存在时返回默认值 {@link Constants#API_DEFAULT_TIMEOUT_MS}
     */
    public int getTimeoutMs(String serviceCode) {
        ApiServiceConfigEntry entry = getConfigEntry(serviceCode);
        return entry != null ? entry.getTimeoutMs() : Constants.API_DEFAULT_TIMEOUT_MS;
    }

    /**
     * 清除指定服务编码的缓存（配置变更后由管理端主动调用）。
     *
     * @param serviceCode 服务编码
     */
    public void invalidate(String serviceCode) {
        serviceConfigCache.invalidate(serviceCode);
        log.info("已清除 API 服务配置缓存, serviceCode={}", serviceCode);
    }

    /**
     * API 服务配置缓存条目，包含实体、解析后的配置、重试次数与超时时间。
     */
    @lombok.Data
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    @lombok.Builder
    public static class ApiServiceConfigEntry {

        /** API 服务实体（含 serviceCode、appName、method、url 等） */
        private ApiService apiService;

        /** 解析后的 YAML 配置 DTO */
        private ApiServiceConfigDTO configDTO;

        /** API 调用重试次数 */
        private int retry;

        /** API 调用超时时间（毫秒） */
        private int timeoutMs;
    }
}
