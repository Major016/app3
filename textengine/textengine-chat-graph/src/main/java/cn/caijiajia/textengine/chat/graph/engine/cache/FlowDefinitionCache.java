package cn.caijiajia.textengine.chat.graph.engine.cache;

import cn.caijiajia.textengine.chat.graph.admin.model.EffectiveFlowQueryReq;
import cn.caijiajia.textengine.chat.graph.admin.model.EffectiveFlowQueryResp;
import cn.caijiajia.textengine.chat.graph.admin.model.FlowVersionWithSamplingModel;
import cn.caijiajia.textengine.chat.graph.admin.service.ChatGraphAdminQueryService;
import cn.caijiajia.textengine.chat.graph.common.domain.CanvasFlowJson;
import cn.caijiajia.textengine.chat.graph.config.FlowConfigs;
import cn.caijiajia.textengine.chat.graph.config.configbean.ChatGraphCacheConfig;
import cn.caijiajia.textengine.chat.graph.engine.compile.CanvasFlowCompiler;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledFlowDefinition;
import com.alibaba.fastjson.JSON;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 流程定义缓存，管理编译后流程定义的本地缓存。
 * <p>
 * 使用 Caffeine 实现两级缓存：
 * <ul>
 *   <li>flowCode → 生效版本列表（5分钟过期），避免每次灰度路由都查询数据库</li>
 *   <li>flowVersionId → CompiledFlowDefinition（30分钟过期），编译结果复用</li>
 * </ul>
 *
 * @author AI
 * @date 2026-05-07
 */
@Component
public class FlowDefinitionCache {

    private static final Logger log = LoggerFactory.getLogger(FlowDefinitionCache.class);

    /** 管理端流程查询服务 */
    @Autowired
    private ChatGraphAdminQueryService adminQueryService;

    /** 画布流程编译器 */
    @Autowired
    private CanvasFlowCompiler compiler;

    /** 灰度路由服务 */
    @Autowired
    private GrayRouteService grayRouteService;

    /** 配置中心 */
    @Autowired
    private FlowConfigs flowConfigs;

    /** 生效版本列表缓存: flowCode -> List<FlowVersionWithSamplingModel> */
    private Cache<String, List<FlowVersionWithSamplingModel>> versionListCache;

    /** 编译后定义缓存: flowVersionId -> CompiledFlowDefinition */
    private Cache<Long, CompiledFlowDefinition> definitionCache;

    /**
     * 初始化 Caffeine 缓存，读取配置中心的过期时间和最大条数。
     */
    @PostConstruct
    public void init() {
        ChatGraphCacheConfig cacheConfig = flowConfigs.getChatGraphCacheConfig();

        versionListCache = Caffeine.newBuilder()
                .maximumSize(cacheConfig.getFlowVersionListCacheConf().getMaximumSize())
                .expireAfterWrite(cacheConfig.getFlowVersionListCacheConf().getExpireMinutes(), TimeUnit.MINUTES)
                .recordStats()
                .build();

        definitionCache = Caffeine.newBuilder()
                .maximumSize(cacheConfig.getFlowDefinitionCacheConf().getMaximumSize())
                .expireAfterWrite(cacheConfig.getFlowDefinitionCacheConf().getExpireMinutes(), TimeUnit.MINUTES)
                .recordStats()
                .build();

        log.info("FlowDefinitionCache 初始化完成, versionListExpire={}min, versionListMaxSize={}, "
                        + "definitionExpire={}min, definitionMaxSize={}",
                cacheConfig.getFlowVersionListCacheConf().getExpireMinutes(),
                cacheConfig.getFlowVersionListCacheConf().getMaximumSize(),
                cacheConfig.getFlowDefinitionCacheConf().getExpireMinutes(),
                cacheConfig.getFlowDefinitionCacheConf().getMaximumSize());
    }

    /**
     * 根据 flowCode 加载编译后的流程定义，内部通过灰度路由选择版本。
     * <p>
     * 优先从版本列表缓存获取，未命中则查询数据库并写入缓存。
     *
     * @param flowCode 流程编码
     * @param uid      用户ID，用于灰度路由哈希计算
     * @return 编译后的流程定义
     * @throws IllegalArgumentException 流程无可用的生效版本
     */
    public CompiledFlowDefinition loadByFlowCode(String flowCode, String uid) {
        List<FlowVersionWithSamplingModel> versions = versionListCache.get(flowCode, key -> {
            EffectiveFlowQueryReq req = EffectiveFlowQueryReq.builder()
                    .flowCode(key)
                    .build();
            EffectiveFlowQueryResp resp = adminQueryService.queryEffectiveFlow(req);
            if (resp == null || resp.getVersions() == null || resp.getVersions().isEmpty()) {
                throw new IllegalArgumentException("流程无可用的生效版本: " + key);
            }
            return resp.getVersions();
        });

        FlowVersionWithSamplingModel selected = grayRouteService.route(versions, uid);
        return getOrCompile(selected);
    }

    /**
     * 根据 flowVersionId 直接加载指定版本的编译后流程定义。
     * <p>
     * 第一次加载时查数据库获取版本信息，后续直接走定义缓存。
     *
     * @param flowCode      流程编码
     * @param flowVersionId 版本ID
     * @return 编译后的流程定义
     * @throws IllegalArgumentException 版本不存在
     */
    public CompiledFlowDefinition loadByFlowVersionId(String flowCode, Long flowVersionId) {
        CompiledFlowDefinition cached = definitionCache.getIfPresent(flowVersionId);
        if (cached != null) {
            return cached;
        }

        List<FlowVersionWithSamplingModel> versions = versionListCache.get(flowCode, key -> {
            EffectiveFlowQueryReq req = EffectiveFlowQueryReq.builder()
                    .flowCode(key)
                    .build();
            EffectiveFlowQueryResp resp = adminQueryService.queryEffectiveFlow(req);
            if (resp == null || resp.getVersions() == null || resp.getVersions().isEmpty()) {
                throw new IllegalArgumentException("流程版本不存在: flowCode=" + key);
            }
            return resp.getVersions();
        });

        FlowVersionWithSamplingModel targetVersion = versions.stream()
                .filter(v -> flowVersionId.equals(v.getFlowVersionId()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "指定版本未找到: flowCode=" + flowCode + ", versionId=" + flowVersionId));

        return getOrCompile(targetVersion);
    }

    /**
     * 从定义缓存获取或编译流程定义，编译时设置 FlowVersionStatus。
     *
     * @param versionModel 版本 Model
     * @return 编译后的流程定义
     */
    public CompiledFlowDefinition getOrCompile(FlowVersionWithSamplingModel versionModel) {
        Long versionId = versionModel.getFlowVersionId();

        return definitionCache.get(versionId, key -> {
            CanvasFlowJson canvasFlowJson = JSON.parseObject(versionModel.getConfigContent(), CanvasFlowJson.class);
            CompiledFlowDefinition compiled = compiler.compile(key, canvasFlowJson);
            compiled.setFlowVersionStatus(versionModel.getStatus());
            compiled.setVersion(versionModel.getVersion());
            if (versionModel.getFlowName() != null && !versionModel.getFlowName().isEmpty()) {
                compiled.setFlowName(versionModel.getFlowName());
            }
            compiled.setFlowLevel(versionModel.getFlowLevel());

            log.info("编译流程定义完成, flowCode={}, versionId={}, version={}, status={}",
                    compiled.getFlowCode(), key, versionModel.getVersion(), versionModel.getStatus());
            return compiled;
        });
    }

    /**
     * 根据版本ID获取已缓存的编译定义。
     *
     * @param flowVersionId 流程版本ID
     * @return 编译后的流程定义，未缓存则返回null
     */
    public CompiledFlowDefinition getCompiledDefinition(Long flowVersionId) {
        return definitionCache.getIfPresent(flowVersionId);
    }

    /**
     * 清除指定 flowCode 的版本列表缓存（配置变更后由管理端主动调用）。
     *
     * @param flowCode 流程编码
     */
    public void invalidateVersionList(String flowCode) {
        versionListCache.invalidate(flowCode);
        log.info("已清除版本列表缓存, flowCode={}", flowCode);
    }

    /**
     * 清除指定版本的编译定义缓存。
     *
     * @param flowVersionId 版本ID
     */
    public void invalidateDefinition(Long flowVersionId) {
        definitionCache.invalidate(flowVersionId);
        log.info("已清除编译定义缓存, flowVersionId={}", flowVersionId);
    }
}
