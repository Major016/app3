package cn.caijiajia.collectioncore.service.aiaction.gate;

import cn.caijiajia.collectioncore.domain.bo.aiaction.GateResult;
import cn.caijiajia.collectioncore.domain.enums.aiaction.ActionGateType;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.ActionExecuteRecord;

/**
 * ai策略动作准入网关
 *
 * @author yaosongbing
 **/
public interface AiDecisionActionGate {


    /**
     * 执行准入网关规则
     *
     * @param record ai动作参数
     * @return 准入网关结果
     */
    GateResult handle(ActionExecuteRecord record);


    /**
     * 准入网关类型
     *
     * @return ActionGateType
     */
    ActionGateType actionGateType();


}
