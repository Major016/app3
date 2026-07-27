package cn.caijiajia.collectioncore.domain.enums.aiaction;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

/**
 * 事件类型
 *
 * @author yaosongbing
 **/
@AllArgsConstructor
@Getter
public enum AiDecisionEventType {

    /**
     * 登录
     */
    LOGIN("login"),

    /**
     * 用户还款
     */
    USR_RPY("usr_rpy_rst_dhai"),


    /**
     * 原子事件_智催外呼结果消息
     */
    AI_CALL_RESULT("system_atom_AI_CALL_RESULT_MSG"),


    /**
     * 停催
     */
    CASE_STOP("case_stop"),



    /**
     * 扣款结果
     */
    DEDUCTION_RESULT("deduction_result");


    private final String code;


    /**
     * 解析AI决策事件类型
     *
     * @param eventTypeCode 事件类型编码
     * @return AiDecisionEventType
     */
    public static AiDecisionEventType parseAiDecisionEventType(String eventTypeCode) {
        if (StringUtils.isBlank(eventTypeCode)) {
            return null;
        }
        for (AiDecisionEventType eventType : AiDecisionEventType.values()) {
            if (StringUtils.equals(eventType.getCode(), eventTypeCode)) {
                return eventType;
            }
        }
        return null;
    }

}
