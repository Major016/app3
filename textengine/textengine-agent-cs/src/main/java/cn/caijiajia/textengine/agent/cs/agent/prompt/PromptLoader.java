package cn.caijiajia.textengine.agent.cs.agent.prompt;

import cn.caijiajia.textengine.agent.cs.agent.context.AgentLevel;
import cn.caijiajia.textengine.agent.cs.config.CsAgentConfigs;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Prompt 加载器
 *
 * <p>负责从 resources/prompts 目录加载 Prompt 文档</p>
 * <p>启动时预加载所有 Prompt，缓存在内存中</p>
 *
 * @author zhangshixi + claude
 * @date 2026-03-05
 */
@Slf4j
@Component
public class PromptLoader {

    @Autowired
    private CsAgentConfigs csAgentConfigs;

    /**
     * 获取 System Prompt（根据 Level）
     *
     * @param level 能力级别
     * @return System Prompt 内容
     */
    public String getSystemPrompt(AgentLevel level) {
        String prompt = AgentLevel.L1.equals(level) ? csAgentConfigs.getL1SystemPrompt() : csAgentConfigs.getL2SystemPrompt();
        if (StringUtils.isBlank(prompt)) {
            log.error("System Prompt 不存在: level={}", level);
            throw new RuntimeException("System Prompt 不存在: " + level);
        }
        return prompt;
    }

    /**
     * 获取 System Prompt（根据 Level）
     *
     * @return System Prompt 内容
     */
    public String getDynamicPrompt() {
        return csAgentConfigs.getDynamicPrompt();
    }
}
