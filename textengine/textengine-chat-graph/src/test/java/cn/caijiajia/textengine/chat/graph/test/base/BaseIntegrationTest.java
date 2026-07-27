package cn.caijiajia.textengine.chat.graph.test.base;

import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.textengine.chat.graph.admin.model.EffectiveFlowQueryReq;
import cn.caijiajia.textengine.chat.graph.admin.service.ChatGraphAdminQueryService;
import cn.caijiajia.textengine.chat.graph.common.constant.RedisConstants;
import cn.caijiajia.textengine.chat.graph.engine.cache.FlowDefinitionCache;
import cn.caijiajia.textengine.chat.graph.engine.context.NodeExecutionState;
import cn.caijiajia.textengine.chat.graph.test.config.EmbeddedRedisConfig;
import cn.caijiajia.textengine.chat.graph.test.executor.SqlTestExecutionListener;
import cn.caijiajia.textengine.chat.graph.test.support.EngineIntegrationTestSupport;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import javax.annotation.Resource;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * chat-graph 集成测试基类。
 *
 * @author AI
 * @since 2026-05-21
 */
@RunWith(SqlTestExecutionListener.class)
@SpringBootTest(classes = ChatGraphTestApplication.class)
@ActiveProfiles("local")
@Import(EmbeddedRedisConfig.class)
public abstract class BaseIntegrationTest {

    /** JDBC 查询模板。 */
    @Autowired
    protected JdbcTemplate jdbcTemplate;

    /** Redis 客户端。 */
    @Resource(name = "textengine")
    protected RedisClient redisClient;

    /** 流程定义缓存。 */
    @Autowired
    protected FlowDefinitionCache flowDefinitionCache;

    /**
     * 清理 H2 表和 Redis 流程上下文。
     */
    @Before
    public void cleanIntegrationState() {
        EngineIntegrationTestSupport.cleanEngineTables(jdbcTemplate);
        redisClient.getRedisOps().delete(redisClient.getRedisOps().keys("te:flow:*"));
    }

    /**
     * 读取 Redis 中缓存的当前节点状态。
     *
     * @param flowInstanceId 流程实例 ID
     * @return 当前节点状态
     */
    protected NodeExecutionState readNodeState(String flowInstanceId) {
        String json = redisClient.get(RedisConstants.FLOW_NODE_STATE_KEY_PREFIX + flowInstanceId);
        return json == null || json.isEmpty() ? null : JSON.parseObject(json, NodeExecutionState.class);
    }

    /**
     * 配置有效流程查询 Mock，并清理对应 flowCode 的版本列表缓存。
     *
     * @param queryService  管理端查询服务 Mock
     * @param flowCode      流程编码
     * @param flowVersionId 流程版本 ID
     * @param flowJson      流程 JSON
     */
    protected void mockEffectiveFlow(ChatGraphAdminQueryService queryService,
                                     String flowCode,
                                     Long flowVersionId,
                                     String flowJson) {
        flowDefinitionCache.invalidateVersionList(flowCode);
        flowDefinitionCache.invalidateDefinition(flowVersionId);
        when(queryService.queryEffectiveFlow(any(EffectiveFlowQueryReq.class)))
                .thenReturn(EngineIntegrationTestSupport.effectiveFlow(flowCode, flowVersionId, flowJson));
    }

    /**
     * 配置多个有效流程查询 Mock，并清理对应缓存。
     *
     * @param queryService 管理端查询服务 Mock
     * @param flowConfigs  flowCode 到流程版本配置的映射
     */
    protected void mockEffectiveFlows(ChatGraphAdminQueryService queryService,
                                      Map<String, EngineIntegrationTestSupport.FlowConfig> flowConfigs) {
        for (Map.Entry<String, EngineIntegrationTestSupport.FlowConfig> entry : flowConfigs.entrySet()) {
            flowDefinitionCache.invalidateVersionList(entry.getKey());
            flowDefinitionCache.invalidateDefinition(entry.getValue().getFlowVersionId());
        }
        when(queryService.queryEffectiveFlow(any(EffectiveFlowQueryReq.class)))
                .thenAnswer(invocation -> {
                    EffectiveFlowQueryReq req = invocation.getArgument(0);
                    EngineIntegrationTestSupport.FlowConfig config = flowConfigs.get(req.getFlowCode());
                    if (config == null) {
                        return null;
                    }
                    return EngineIntegrationTestSupport.effectiveFlow(
                            req.getFlowCode(), config.getFlowVersionId(), config.getFlowJson());
                });
    }
}
