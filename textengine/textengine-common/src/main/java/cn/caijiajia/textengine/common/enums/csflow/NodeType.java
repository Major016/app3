package cn.caijiajia.textengine.common.enums.csflow;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 流程节点类型枚举
 *
 * @author shijianpeng
 */
@AllArgsConstructor
@Getter
public enum NodeType {

    START("start", "开始"),
    JUDGEMENT("judgement", "判断"),
    REPLY("reply", "回复"),
    CALL_API("callApi", "调用服务"),
    FILL_SLOT("fillSlot", "信息收集"),
    SUB_FLOW("subFlow", "子流程"),
    RETURN("return", "返回"),
    TRANSFER_TO_HUMAN("transferToHuman", "转人工"),
    ESCALATE("escalate", "升级"),
    SESSION_START("sessionStart", "会话开始"),
    SESSION_END("sessionEnd", "会话结束"),
    ;

    private final String code;
    private final String desc;
}
