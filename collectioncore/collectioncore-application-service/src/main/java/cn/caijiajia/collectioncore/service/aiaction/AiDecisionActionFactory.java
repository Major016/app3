package cn.caijiajia.collectioncore.service.aiaction;

import cn.caijiajia.collectioncore.domain.enums.aidecision.ActionType;
import cn.caijiajia.collectioncore.service.aiaction.executor.AiDecisionActionExecutor;
import cn.caijiajia.collectioncore.service.aiaction.executor.AiDecisionEventExecutor;
import cn.caijiajia.collectioncore.service.aiaction.gate.AiDecisionActionGate;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * ai策略动作相关简单工厂
 *
 * @author yaosongbing
 **/
@Service
@Slf4j
public class AiDecisionActionFactory {

    @Autowired
    private List<AiDecisionActionGate> aiDecisionActionGates;

    @Autowired
    private List<AiDecisionActionExecutor> aiDecisionActionExecutors;

    @Autowired
    private List<AiDecisionEventExecutor> aiDecisionEventExecutors;


    private Map<String, AiDecisionActionGate> aiDecisionActionGatesContainer;

    private Map<String, AiDecisionEventExecutor> aiDecisionEventExecutorsContainer;


    /**
     * 初始化所有工厂容器
     */
    @PostConstruct
    public void init() {
        aiDecisionActionGatesContainer = Optional.ofNullable(aiDecisionActionGates)
                .orElseGet(Collections::emptyList)
                .stream().collect(Collectors.toMap(aiDecisionActionGate -> aiDecisionActionGate.actionGateType().name(), Function.identity(), (o, n) -> n));

        aiDecisionEventExecutorsContainer = Optional.ofNullable(aiDecisionEventExecutors)
                .orElseGet(Collections::emptyList)
                .stream().collect(Collectors.toMap(AiDecisionEventExecutor::eventType, Function.identity(), (o, n) -> n));
    }


    /**
     * 根据类型获取准入网关实现方式
     *
     * @param actionGateType ai策略动作准入网关类型
     * @return ai策略动作准入网关
     */
    public AiDecisionActionGate getAiDecisionActionGate(String actionGateType) {
        if (StringUtils.isBlank(actionGateType)) {
            throw new CjjServerException(10001, "ai策略动作准入网关类型不能为空");
        }

        AiDecisionActionGate aiDecisionActionGate = aiDecisionActionGatesContainer.get(actionGateType);
        if (Objects.isNull(aiDecisionActionGate)) {
            throw new CjjServerException(10001, String.format("不支持该类型的准入网关[%s]", actionGateType));
        }

        return aiDecisionActionGate;
    }

    /**
     * 根据动作类型获取执行器
     *
     * @param actionType 动作类型
     * @return ai策略动作执行器
     */
    public AiDecisionActionExecutor getAiDecisionActionExecutor(String actionType) {
        if (StringUtils.isBlank(actionType)) {
            throw new CjjServerException(10001, "动作类型不能为空");
        }

        ActionType actionTypeEnum = ActionType.valueOf(actionType);
        return Optional.ofNullable(aiDecisionActionExecutors)
                .orElseGet(Collections::emptyList)
                .stream()
                .filter(aiDecisionActionExecutor -> aiDecisionActionExecutor.supports(actionTypeEnum))
                .findFirst()
                .orElseThrow(() -> new CjjServerException(10001, String.format("不支持该类型动作[%s]", actionType)));
    }

    /**
     * 根据事件类型获取执行器
     *
     * @param eventType 事件类型
     * @return ai策略事件执行器
     */
    public AiDecisionEventExecutor getAiDecisionEventExecutor(String eventType) {
        if (StringUtils.isBlank(eventType)) {
            throw new CjjServerException(10001, "事件类型不能为空");
        }

        AiDecisionEventExecutor aiDecisionEventExecutor = aiDecisionEventExecutorsContainer.get(eventType);
        if (Objects.isNull(aiDecisionEventExecutor)) {
            throw new CjjServerException(10001, String.format("不支持该类型事件[%s]", eventType));
        }

        return aiDecisionEventExecutor;
    }

}
