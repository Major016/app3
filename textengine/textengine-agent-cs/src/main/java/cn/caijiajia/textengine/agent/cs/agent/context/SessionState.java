package cn.caijiajia.textengine.agent.cs.agent.context;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 会话状态数据模型
 *
 * @author zhangshixi + claude
 * @date 2026-03-05
 */
@Data
public class SessionState {

    /**
     * 会话ID
     */
    private String sessionId;

    /**
     * 用户ID
     */
    private String userId;

    /**
     * 当前能力级别
     */
    private AgentLevel level;

    /**
     * 当前激活的 SKILLS 集合
     * <p>Key: SKILL 名称，Value: Reference 名称列表</p>
     */
    private Map<String, List<String>> activeSkills;

    /**
     * 会话创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 会话更新时间
     */
    private LocalDateTime updatedAt;
}
