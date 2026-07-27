package cn.caijiajia.textengine.chat.graph.common.constant;

import cn.caijiajia.textengine.chat.graph.admin.parse.node.CallApiNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.EscalateNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.FillSlotNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.JudgementNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.ReplyNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.ReturnNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.StartNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.SubFlowNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.TransferToHumanNode;
import cn.caijiajia.textengine.chat.graph.engine.node.callapi.CallApiNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.node.config.BaseNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.node.escalate.EscalateNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.node.fillslot.FillSlotNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.node.judgement.JudgementNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.node.reply.ReplyNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.node.returnnode.ReturnNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.node.start.StartNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.node.subflow.SubFlowNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.node.transfer.TransferToHumanNodeConfig;


/**
 * 流程节点类型枚举。
 * <p>
 * 定义所有支持的节点类型，每个类型对应一个强类型配置类和 YAML 解析节点类。
 *
 * @author AI
 * @date 2026-05-08
 */
public enum FlowNodeType {

    /** 开始节点 */
    START("start", StartNodeConfig.class, StartNode.class),

    /** 机器人回复节点 */
    REPLY("reply", ReplyNodeConfig.class, ReplyNode.class),

    /** 返回节点（流程结束） */
    RETURN("return", ReturnNodeConfig.class, ReturnNode.class),

    /** 判断节点 */
    JUDGEMENT("judgement", JudgementNodeConfig.class, JudgementNode.class),

    /** 调用API节点 */
    CALL_API("callApi", CallApiNodeConfig.class, CallApiNode.class),

    /** 信息收集节点 */
    FILL_SLOT("fillSlot", FillSlotNodeConfig.class, FillSlotNode.class),

    /** 子流程节点 */
    SUB_FLOW("subFlow", SubFlowNodeConfig.class, SubFlowNode.class),

    /** 转人工节点 */
    TRANSFER_TO_HUMAN("transferToHuman", TransferToHumanNodeConfig.class, TransferToHumanNode.class),

    /** 升级节点 */
    ESCALATE("escalate", EscalateNodeConfig.class, EscalateNode.class);

    /** 节点类型编码。 */
    private final String code;

    /** 节点配置类型。 */
    private final Class<? extends BaseNodeConfig> configClass;

    /** YAML 解析节点类型。 */
    private final Class<?> yamlNodeClass;

    /**
     * 构造方法。
     *
     * @param code 节点类型编码
     * @param configClass 节点配置类型
     * @param yamlNodeClass YAML 解析节点类型
     */
    FlowNodeType(String code, Class<? extends BaseNodeConfig> configClass, Class<?> yamlNodeClass) {
        this.code = code;
        this.configClass = configClass;
        this.yamlNodeClass = yamlNodeClass;
    }

    /**
     * 获取节点类型编码。
     *
     * @return 节点类型编码
     */
    public String getCode() {
        return code;
    }

    /**
     * 获取节点配置类型。
     *
     * @return 节点配置类型
     */
    public Class<? extends BaseNodeConfig> getConfigClass() {
        return configClass;
    }

    /**
     * 获取 YAML 解析节点类型。
     *
     * @return YAML 解析节点类型
     */
    public Class<?> getYamlNodeClass() {
        return yamlNodeClass;
    }

    /**
     * 根据编码解析节点类型。
     *
     * @param code 节点类型编码
     * @return 对应的枚举值
     * @throws IllegalArgumentException 找不到对应类型时抛出
     */
    public static FlowNodeType fromCode(String code) {
        for (FlowNodeType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("未知的节点类型: " + code);
    }
}
