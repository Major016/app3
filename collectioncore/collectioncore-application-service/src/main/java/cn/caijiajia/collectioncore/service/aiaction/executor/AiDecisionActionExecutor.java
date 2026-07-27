package cn.caijiajia.collectioncore.service.aiaction.executor;

import cn.caijiajia.collectioncore.domain.enums.aidecision.ActionType;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.ActionExecuteRecord;

/**
 * ai策略动作执行器
 *
 * @author yaosongbing
 **/
public interface AiDecisionActionExecutor {

    /**
     * 执行动作
     *
     * @param actionExecuteRecord 动作执行记录
     */
    void execute(ActionExecuteRecord actionExecuteRecord);

    /**
     * 是否支持该动作类型
     *
     * @param actionType 动作类型
     * @return true-支持
     */
    boolean supports(ActionType actionType);
}
