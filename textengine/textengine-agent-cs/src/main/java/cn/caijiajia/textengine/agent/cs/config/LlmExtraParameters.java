package cn.caijiajia.textengine.agent.cs.config;

import cn.caijiajia.textengine.agent.cs.agent.context.AgentLevel;
import cn.caijiajia.textengine.agent.cs.agent.llm.LlmProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * LLM 自定义参数解析器
 *
 * <p>根据模型供应商构建对应的非 OpenAI 标准扩展参数</p>
 * <p>这些参数通过 LangChain4j 的 customParameters 注入到请求体顶层</p>
 *
 * @author zhangshixi + claude
 * @since 2026-03-13
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LlmExtraParameters {

    private final CsAgentProperties properties;

    /**
     * 根据 Agent 级别构建对应的 LLM 扩展参数
     *
     * <p>自动从 L1/L2 配置中获取模型名称和 thinking 参数</p>
     *
     * @param level Agent 能力级别
     * @return 自定义参数 Map（注入到请求体顶层），无扩展参数时返回空 Map
     */
    public Map<String, Object> resolve(AgentLevel level) {
        String modelName;
        Boolean enableThinking;
        Integer thinkingBudget;

        if (level == AgentLevel.L1) {
            CsAgentProperties.L1Config l1 = properties.getL1();
            modelName = l1.getModel();
            enableThinking = l1.getEnableThinking();
            thinkingBudget = l1.getThinkingBudget();
        } else {
            CsAgentProperties.L2Config l2 = properties.getL2();
            modelName = l2.getModel();
            enableThinking = l2.getEnableThinking();
            thinkingBudget = l2.getThinkingBudget();
        }

        LlmProvider provider = LlmProvider.fromModelName(modelName);

        switch (provider) {
            case QWEN:
                return buildQwenParams(enableThinking, thinkingBudget);
            case DEEPSEEK:
                return buildDeepSeekParams();
            default:
                log.debug("未识别的模型供应商: {}，不注入自定义参数", modelName);
                return Collections.emptyMap();
        }
    }

    /**
     * 阿里云千问系列扩展参数
     *
     * @see <a href="https://help.aliyun.com/document_detail/2712576.html">阿里云通义千问 API 文档</a>
     */
    private Map<String, Object> buildQwenParams(Boolean enableThinking, Integer thinkingBudget) {
        Map<String, Object> params = new HashMap<>();

        if (enableThinking != null) {
            params.put("enable_thinking", enableThinking);
        }
        if (thinkingBudget != null) {
            params.put("thinking_budget", thinkingBudget);
        }

        log.debug("千问自定义参数: {}", params);
        return params;
    }

    /**
     * DeepSeek 扩展参数（预留）
     */
    private Map<String, Object> buildDeepSeekParams() {
        return Collections.emptyMap();
    }
}
