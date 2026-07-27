package cn.caijiajia.textengine.knowledge.rule.context.msg;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 机器人知识导图回复消息体
 * <p>
 * 树形结构，前端渲染为可交互的知识导图。
 * 用户点击叶子节点时，自动发送对应的 question 文本。
 *
 * @author chatbotflow
 * @since 2026-03-25
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BotKnowledgeMapPayload {

    /** 引导文案 */
    private String guideText;

    /**
     * 选型
     */
    private List<Node> options;

    /**
     * 知识导图节点
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Node {

        /** 节点唯一标识 */
        private String id;

        /** 节点展示名称 */
        private String label;

        private String rootId;

        /** 关联的问题ID（叶子节点） */
        private String questionId;

        /** 完整问题文本（用户点击时发送） */
        private String question;

    }
}
