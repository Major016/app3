package cn.caijiajia.textengine.agent.cs.service;

import cn.caijiajia.textengine.agent.cs.agent.extension.SessionLockManager;
import cn.caijiajia.textengine.agent.cs.config.CsAgentConfiguration;
import cn.caijiajia.textengine.agent.cs.config.CsAgentProperties;
import cn.caijiajia.textengine.common.domain.Context;
import cn.caijiajia.textengine.common.domain.FlowResult;
import cn.caijiajia.textengine.common.enums.RobotType;
import com.alibaba.fastjson.JSONObject;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.model.chat.ChatModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.lang.reflect.Method;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

/**
 * CsAgentRobotExecutor 集成测试
 *
 * <p>需要完整 Spring 上下文，当前无法在离线环境运行（依赖外部配置和服务注册），待基础设施就绪后启用</p>
 *
 * @author Claude
 * @since 2026-03-03
 */
@org.junit.jupiter.api.Disabled("集成测试：需要完整 Spring 上下文，外部配置和服务注册")
@SpringBootTest(classes = {
        CsAgentConfiguration.class,
        CsAgentRobotExecutor.class
})
@EnableConfigurationProperties(CsAgentProperties.class)
class CsAgentRobotExecutorTest {

    @Autowired
    private CsAgentRobotExecutor executor;

    @Autowired
    private ChatModel chatModel;

    @Autowired
    private ChatMemoryProvider memoryProvider;

    @MockBean
    private SessionLockManager sessionLockManager;

    @Autowired
    private CsAgentProperties properties;

    @BeforeEach
    void setUp() {
        // Mock SessionLockManager 的 executeWithLock 方法
        // 直接执行传入的 action，模拟成功获取锁的情况
        when(sessionLockManager.executeWithLock(anyString(), anyLong(), anyLong(), any()))
                .thenAnswer(invocation -> {
                    Supplier<?> action = invocation.getArgument(3);
                    return action.get();
                });
    }

    @Test
    void testGetRobotType() {
        String robotType = executor.getRobotType();
        assertThat(robotType).isEqualTo(RobotType.INNER_AGENT.name());
    }

    @Test
    void testExecutorInitialization() {
        assertThat(executor).isNotNull();
        assertThat(chatModel).isNotNull();
        assertThat(memoryProvider).isNotNull();
    }

    @Test
    void testExecute_withValidContext() {
        // 构建测试上下文
        Context context = Context.builder()
                .sessionId("test_session_001")
                .messageId("msg_001")
                .userCurrChatMessage("你好")
                .build();

        // 执行
        Flux<FlowResult> resultFlux = executor.execute(context);

        // 验证结果
        StepVerifier.create(resultFlux)
                .assertNext(result -> {
                    assertThat(result).isNotNull();
                    assertThat(result.getInvokeId()).isEqualTo("msg_001");
                    assertThat(result.getFlowId()).isEqualTo(RobotType.INNER_AGENT.name());
                    assertThat(result.getSuccess()).isTrue();
                    assertThat(result.getContent()).isNotEmpty();
                    assertThat(result.getLatencyMs()).isGreaterThan(0);
                })
                .verifyComplete();
    }

    @Test
    void testExecute_withNullSessionId() {
        Context context = Context.builder()
                .sessionId(null)
                .messageId("msg_002")
                .userCurrChatMessage("测试消息")
                .build();

        Flux<FlowResult> resultFlux = executor.execute(context);

        // 应该返回错误结果
        StepVerifier.create(resultFlux)
                .assertNext(result -> {
                    assertThat(result).isNotNull();
                    assertThat(result.getSuccess()).isFalse();
                })
                .verifyComplete();
    }

    @Test
    void testExecute_withConcurrentRequest() {
        // Mock 锁获取失败的情况
        when(sessionLockManager.executeWithLock(eq("concurrent_session"), anyLong(), anyLong(), any()))
                .thenThrow(new RuntimeException("会话正在处理中，请稍后重试"));

        Context context = Context.builder()
                .sessionId("concurrent_session")
                .messageId("msg_003")
                .userCurrChatMessage("并发测试")
                .build();

        Flux<FlowResult> resultFlux = executor.execute(context);

        // 应该返回并发错误结果
        StepVerifier.create(resultFlux)
                .assertNext(result -> {
                    assertThat(result).isNotNull();
                    assertThat(result.getSuccess()).isFalse();
                    assertThat(result.getErrorCode()).isEqualTo("CONCURRENT_REQUEST");
                    assertThat(result.getErrorMessage()).contains("上一条消息正在处理中");
                })
                .verifyComplete();
    }

    /**
     * 测试 buildContextJson 方法（通过反射）
     */
    @Test
    void testBuildContextJson() throws Exception {
        // 构建测试上下文
        Context context = Context.builder()
                .sessionId("test_session_context")
                .messageId("msg_context_001")
                .stream(false)
                .build();

        // 通过反射调用 private 方法
        Method buildContextJsonMethod = CsAgentRobotExecutor.class.getDeclaredMethod("buildContextJson", Context.class);
        buildContextJsonMethod.setAccessible(true);
        String contextJson = (String) buildContextJsonMethod.invoke(executor, context);

        // 验证结果
        assertThat(contextJson).isNotNull();
        assertThat(contextJson).isNotEmpty();

        // 解析 JSON 并验证结构
        JSONObject contextObj = JSONObject.parseObject(contextJson);
        assertThat(contextObj).isNotNull();
        assertThat(contextObj.containsKey("llm_params")).isTrue();

        JSONObject llmParams = contextObj.getJSONObject("llm_params");
        assertThat(llmParams).isNotNull();
        assertThat(llmParams.containsKey("stream")).isTrue();
        assertThat(llmParams.containsKey("temperature")).isTrue();
        assertThat(llmParams.containsKey("max_tokens")).isTrue();

        // 验证字段值
        assertThat(llmParams.getBoolean("stream")).isFalse();
        assertThat(llmParams.getDouble("temperature")).isEqualTo(properties.getLlm().getTemperature());
        assertThat(llmParams.getInteger("max_tokens")).isEqualTo(properties.getLlm().getMaxTokens());
    }

    /**
     * 测试 buildContextJson 方法 - stream=true 的情况
     */
    @Test
    void testBuildContextJson_withStreamTrue() throws Exception {
        // 构建测试上下文
        Context context = Context.builder()
                .sessionId("test_session_stream")
                .messageId("msg_stream_001")
                .stream(true)
                .build();

        // 通过反射调用 private 方法
        Method buildContextJsonMethod = CsAgentRobotExecutor.class.getDeclaredMethod("buildContextJson", Context.class);
        buildContextJsonMethod.setAccessible(true);
        String contextJson = (String) buildContextJsonMethod.invoke(executor, context);

        // 验证结果
        assertThat(contextJson).isNotNull();

        JSONObject contextObj = JSONObject.parseObject(contextJson);
        JSONObject llmParams = contextObj.getJSONObject("llm_params");

        // 验证 stream 字段为 true
        assertThat(llmParams.getBoolean("stream")).isTrue();
    }
}
