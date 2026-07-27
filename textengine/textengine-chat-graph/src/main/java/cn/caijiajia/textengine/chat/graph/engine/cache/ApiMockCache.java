package cn.caijiajia.textengine.chat.graph.engine.cache;

import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.config.FlowConfigs;
import cn.caijiajia.textengine.chat.graph.config.configbean.ApiMockWhitelistConfig;
import cn.caijiajia.textengine.chat.graph.config.configbean.ChatGraphCacheConfig;
import cn.caijiajia.textengine.chat.graph.dao.FlowScenarioRepository;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowScenario;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.yaml.snakeyaml.Yaml;

import javax.annotation.PostConstruct;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * API Mock 数据缓存，管理测试场景的 mock 数据。
 * <p>
 * 使用 Caffeine 缓存：key=flowCode:scenarioCode → mocks Map（serviceCode → mockData），
 * 缓存中完成 scenarioYaml 的解析，避免每次调用都查库和重新解析。
 * <p>
 * 同时提供按 uid + flowCode 查询 mock 数据的方法，通过 FlowConfigs 白名单配置
 * 将 uid 绑定到特定场景。
 * <p>
 * sequence mock（按调用次数序列消费）的计数器由本类维护，
 * key 格式为 instanceId:serviceCode，value 为调用次数。
 *
 * @author AI
 * @since 2026-05-18
 */
@Component
public class ApiMockCache {

    private static final Logger log = LoggerFactory.getLogger(ApiMockCache.class);

    /** 场景数据仓储 */
    @Autowired
    private FlowScenarioRepository flowScenarioRepository;

    /** 配置中心 */
    @Autowired
    private FlowConfigs flowConfigs;

    /** Mock 数据缓存: "flowCode:scenarioCode" -> Map<serviceCode, mockData> */
    private Cache<String, Map<String, Object>> mockDataCache;

    /** sequence mock 调用计数器: "instanceId:serviceCode" -> callIndex */
    private final ConcurrentHashMap<String, Integer> sequenceCallCounters = new ConcurrentHashMap<>();

    /**
     * 初始化 Caffeine 缓存。
     */
    @PostConstruct
    public void init() {
        ChatGraphCacheConfig cacheConfig = flowConfigs.getChatGraphCacheConfig();
        int expireMinutes = cacheConfig.getFlowVersionListCacheConf().getExpireMinutes();
        int maximumSize = cacheConfig.getFlowVersionListCacheConf().getMaximumSize();

        mockDataCache = Caffeine.newBuilder()
                .maximumSize(maximumSize)
                .expireAfterWrite(expireMinutes, TimeUnit.MINUTES)
                .recordStats()
                .build();

        log.info("ApiMockCache 初始化完成, expire={}min, maxSize={}", expireMinutes, maximumSize);
    }

    /**
     * 根据 flowCode 和 scenarioCode 获取 mock 数据映射。
     * <p>
     * 优先从缓存获取，未命中则查询数据库并解析 YAML 后写入缓存。
     *
     * @param flowCode     流程编码
     * @param scenarioCode 场景编码
     * @return mock 数据映射，key 为服务编码，value 为 mock 数据；不存在返回空 Map
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getMocks(String flowCode, String scenarioCode) {
        String cacheKey = flowCode + ":" + scenarioCode;
        return mockDataCache.get(cacheKey, key -> {
            FlowScenario scenario = flowScenarioRepository.findByCode(flowCode, scenarioCode);
            if (scenario == null || scenario.getScenarioYaml() == null) {
                return Collections.emptyMap();
            }
            try {
                Yaml yaml = new Yaml();
                Object data = yaml.load(scenario.getScenarioYaml());
                if (!(data instanceof List)) {
                    return Collections.emptyMap();
                }
                List<Object> scenarioList = (List<Object>) data;
                if (scenarioList.isEmpty()) {
                    return Collections.emptyMap();
                }
                Object first = scenarioList.get(0);
                if (!(first instanceof Map)) {
                    return Collections.emptyMap();
                }
                Map<String, Object> scenarioMap = (Map<String, Object>) first;
                Object mocks = scenarioMap.get("mocks");
                if (mocks instanceof Map) {
                    log.info("加载 Mock 数据, flowCode={}, scenarioCode={}, serviceCount={}",
                            flowCode, scenarioCode, ((Map<?, ?>) mocks).size());
                    return (Map<String, Object>) mocks;
                }
                return Collections.emptyMap();
            } catch (Exception e) {
                log.warn("解析测试场景mocks失败, flowCode={}, scenarioCode={}", flowCode, scenarioCode, e);
                return Collections.emptyMap();
            }
        });
    }

    /**
     * 根据 uid 和 flowCode 查找白名单绑定的场景，返回该场景的 mock 数据。
     * <p>
     * 从 FlowConfigs 白名单配置中匹配 uid + flowCode → scenarioCode，
     * 再通过 scenarioCode 获取 mock 数据。白名单无匹配时返回 null。
     *
     * @param uid      用户ID
     * @param flowCode 流程编码
     * @return mock 数据映射，白名单未匹配返回 null
     */
    public Map<String, Object> getMocksByUid(String uid, String flowCode) {
        if (uid == null || flowCode == null) {
            return null;
        }
        ApiMockWhitelistConfig whitelistConfig = flowConfigs.getApiMockWhitelistConfig();
        if (whitelistConfig == null || whitelistConfig.getEntries() == null) {
            return null;
        }
        for (ApiMockWhitelistConfig.MockWhitelistEntry entry : whitelistConfig.getEntries()) {
            if (uid.equals(entry.getUid()) && flowCode.equals(entry.getFlowCode())) {
                Map<String, Object> mocks = getMocks(flowCode, entry.getScenarioCode());
                return mocks.isEmpty() ? null : mocks;
            }
        }
        return null;
    }

    /**
     * 获取指定服务在 sequence mock 中的当前调用索引（从 0 开始），并自增。
     * <p>
     * 每次调用会将计数器 +1，首次调用返回 0。
     *
     * @param instanceId  流程实例ID
     * @param serviceCode 服务编码
     * @return 当前调用索引
     */
    public int getAndIncrementSequenceIndex(String instanceId, String serviceCode) {
        String counterKey = instanceId + ":" + serviceCode;
        return sequenceCallCounters.merge(counterKey, 0, (old, val) -> old + 1);
    }

    /**
     * 清除指定场景的缓存。
     *
     * @param flowCode     流程编码
     * @param scenarioCode 场景编码
     */
    public void invalidate(String flowCode, String scenarioCode) {
        String cacheKey = flowCode + ":" + scenarioCode;
        mockDataCache.invalidate(cacheKey);
        log.info("已清除 Mock 数据缓存, flowCode={}, scenarioCode={}", flowCode, scenarioCode);
    }

    /**
     * 清除指定实例的 sequence mock 计数器。
     *
     * @param instanceId 流程实例ID
     */
    public void clearSequenceCounters(String instanceId) {
        sequenceCallCounters.keySet().removeIf(key -> key.startsWith(instanceId + ":"));
    }
}
