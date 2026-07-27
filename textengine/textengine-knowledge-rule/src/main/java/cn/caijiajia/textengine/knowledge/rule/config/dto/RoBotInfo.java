package cn.caijiajia.textengine.knowledge.rule.config.dto;

import lombok.Data;

import java.util.List;

/**
 * 客服机器人配置
 *
 * @author zhangyefei@lattebank.com
 * @since 2026-04-03
 */
@Data
public class RoBotInfo {

    /** 机器人ID */
    private String botId;

    /** 机器人名称 */
    private String botName;

    /** 关联渠道列表 */
    private List<String> channelIds;

    /** 关联智能体ID */
    private String agentId;

    /** 关联技能列表 */
    private List<String> skillIds;

    /** 关联工具列表 */
    private List<String> toolIds;

    /** 关联知识分类列表 */
    private List<String> knowledgeCategoryIds;

    /** 关联底部标签列表 */
    private List<String> bottomTabIds;

    /** 租户 **/
    private String tenant;
}
