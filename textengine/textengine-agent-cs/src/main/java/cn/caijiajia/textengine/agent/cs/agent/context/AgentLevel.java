package cn.caijiajia.textengine.agent.cs.agent.context;

import lombok.Getter;

/**
 * Agent 能力级别枚举
 *
 * @author zhangshixi + claude
 * @date 2026-03-05
 */
@Getter
public enum AgentLevel {
    /**
     * L1 级别：基础客服能力
     * - 处理常见问题
     * - 可以调用L1级别工具
     * - 可以加载 SKILL
     * - 可以升级到 L2
     */
    L1("一线智能客服"),

    /**
     * L2 级别：专家客服能力
     * - 处理复杂问题
     * - 可以调用L2级别工具
     * - 可以加载 SKILL
     * - 可以转人工
     */
    L2("二线智能客服");

    /**
     * 等级标签（用于查询 Skills Metadata）
     */
    private final String levelTag;

    AgentLevel(String levelTag) {
        this.levelTag = levelTag;
    }
}
