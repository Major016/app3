package cn.caijiajia.textengine.knowledge.rule.handler.impl;

import cn.caijiajia.aibotengine.constant.enums.InteractiveModulesEnum;
import cn.caijiajia.aibotengine.pojo.bo.CollectWordBO;
import cn.caijiajia.aibotengine.pojo.bo.ContentSelectSdkBO;
import cn.caijiajia.aibotengine.pojo.bo.InfoConfirmSdkBO;
import cn.caijiajia.aibotengine.pojo.bo.ReplySdkBO;
import cn.caijiajia.aibotengine.pojo.dto.CoreSlotModelDto;
import cn.caijiajia.aibotengine.pojo.po.CoreWord;
import cn.caijiajia.aibotengine.service.KfAiRobotService;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.textengine.knowledge.rule.context.enums.KnowledgeType;
import cn.caijiajia.textengine.knowledge.rule.context.enums.MessageType;
import cn.caijiajia.textengine.knowledge.rule.context.knowledge.MultiTerm;
import cn.caijiajia.textengine.knowledge.rule.context.msg.BotFormPayload;
import cn.caijiajia.textengine.knowledge.rule.context.msg.BotMessage;
import cn.caijiajia.textengine.knowledge.rule.context.msg.BotOptionsPayload;
import cn.caijiajia.textengine.knowledge.rule.context.msg.BotTextPayload;
import cn.caijiajia.textengine.knowledge.rule.dto.BusinessPlanResult;
import cn.caijiajia.textengine.knowledge.rule.dto.FactsProcessResult;
import cn.caijiajia.textengine.knowledge.rule.dto.ProcessResult;
import cn.caijiajia.textengine.knowledge.rule.handler.RouteHandler;
import cn.caijiajia.textengine.knowledge.rule.persistence.entity.FlowMessage;
import cn.caijiajia.textengine.knowledge.rule.persistence.mapper.FlowMessageMapper;
import cn.caijiajia.textengine.common.constants.ExtendDataParams;
import cn.caijiajia.textengine.core.manage.BizPlanExecuteClient;
import cn.caijiajia.textengine.common.domain.Context;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 多轮对话路由处理器
 *
 * <p>处理 {@link KnowledgeType#T_MULTI_TERM} 策略，包含两种场景：</p>
 * <ul>
 *   <li>多轮重入：用户选择回复（USER_SELECTION_REPLY）或词槽回复（USER_FORM_REPLY）</li>
 *   <li>经营计划首次执行：知识类型为 MULTI</li>
 * </ul>
 * <p>若 {@link BusinessPlanResult#isNeedRetry()} 为 true（ordersList 仅1条），则自动重执行一次。</p>
 *
 * @author claude
 * @since 2026-04-08
 */
@Slf4j
@Component
public class MultiTermRouteHandler implements RouteHandler<MultiTerm> {

    @Autowired
    private FlowMessageMapper flowMessageMapper;
    @Autowired
    private BizPlanExecuteClient bizPlanExecuteClient;
    @Autowired
    private KfAiRobotService kfAiRobotService;
    @Autowired
    private NoAnswerRouteHandler noAnswerRouteHandler;

    private static final String ORDERS_LIST = "ordersList";

    @Override
    public KnowledgeType getStrategy() {
        return KnowledgeType.T_MULTI_TERM;
    }

    @Override
    public ProcessResult<?> handle(Context context, MultiTerm payload) {
        // 执行经营计划
        BusinessPlanResult<?> bizResult = executeBizPlan(context, payload);
        //  只有筛选场景存在 - ordersList 仅为 1 条时重新执行
        while (bizResult.isNeedRetry()) {
            log.info("[MultiTermRouteHandler] ordersList 仅有1条数据，重新执行经营计划, sessionId={}", context.getSessionId());
            // 重新设置客户输入
            payload.setUserInput(((BotOptionsPayload) bizResult.getAnswer()).getOptions().get(0).getPk());
            payload.setReentry(true);
            payload.setFlowKey(bizResult.getFlowKey());
            payload.setFlowSerial(bizResult.getFlowSerial());
            payload.setFacts(bizResult.getFacts());
            bizResult = executeBizPlan(context, payload);
        }
        // 答案为空的场景下，默认返回未知问
        if (bizResult.getAnswer() == null) {
            return noAnswerRouteHandler.noAnswerResult();
        }
        return ProcessResult.builder()
                .answer(bizResult.getAnswer())
                .answerType(bizResult.getAnswerType())
                .intentionType(KnowledgeType.T_MULTI_TERM.name())
                .intentionId(payload.getQaId())
                .flowKey(bizResult.getFlowKey())
                .flowSerial(bizResult.getFlowSerial())
                .facts(JSON.toJSONString(bizResult.getFacts()))
                .build();
    }

    /**
     * 执行经营计划
     *
     * @param context   上下文
     * @param multiTerm 多轮信息
     * @return 经营计划执行结果
     */
    private BusinessPlanResult<?> executeBizPlan(Context context, MultiTerm multiTerm) {
        log.info("[MultiTermRouteHandler] 执行经营计划, sessionId={}, reEntry={}", context.getSessionId(), multiTerm.isReentry());

        boolean reEntry = multiTerm.isReentry();
        String flowKey;
        String flowSerial;
        Map<String, Object> inputFacts;
        Map<String, Object> outputFacts;
        String userInput = multiTerm.getUserInput();
        if (reEntry) {
            // ========== 多轮重入 ==========
            // 重入场景下flowKey不为空，则认为是内容筛选数量为1且自动执行的场景
            if (StringUtils.isNotBlank(multiTerm.getFlowSerial())
                    && StringUtils.isNotBlank(multiTerm.getFlowKey())) {
                flowKey = multiTerm.getFlowKey();
                flowSerial = multiTerm.getFlowSerial();
                inputFacts = multiTerm.getFacts();
            } else {
                // 查询该会话最近一条经营计划记录，提取 flowKey、flowSerial 和 inputFacts，重入执行
                Condition<FlowMessage> condition = new Condition<>(FlowMessage.class);
                condition.and()
                        .andEqual(FlowMessage::getSessionId, context.getSessionId())
                        .andEqual(FlowMessage::getSource, "U");
                Hints<FlowMessage> hints = new Hints<>();
                hints.addSort("id", Direction.DESC).limit(1);
                List<FlowMessage> historyMessages = flowMessageMapper.findAllByConditionHints(condition, hints);
                if (CollectionUtils.isEmpty(historyMessages)) {
                    log.warn("[MultiTermRouteHandler] 多轮重入但未找到历史经营计划记录, sessionId={}", context.getSessionId());
                    return BusinessPlanResult.builder().needRetry(false).build();
                }
                FlowMessage lastMessage = historyMessages.get(0);
                flowKey = lastMessage.getFlowKey();
                flowSerial = lastMessage.getFlowSerial();
                if (StringUtils.isBlank(flowKey) || StringUtils.isBlank(flowSerial)) {
                    log.warn("[MultiTermRouteHandler] 多轮重入但无对应flowKey和flowSerial, sessionId={}", context.getSessionId());
                    return BusinessPlanResult.builder().needRetry(false).build();
                }
                // 构建重入 inputFacts：合并历史 facts 与当前用户输入
                inputFacts = JSON.parseObject(lastMessage.getInputFacts(), new TypeReference<>() {});
            }

            inputFacts.put("userInput", userInput);
            // 重入场景删除 interruptId 和 enterId
            inputFacts.remove("interruptId");
            inputFacts.remove("enterId");

            log.info("[MultiTermRouteHandler] 重入执行, flowKey={}, flowSerial={}", flowKey, flowSerial);
            outputFacts = bizPlanExecuteClient.runAgainBizFlow(flowKey, flowSerial, inputFacts);

        } else {
            // ========== 首次执行经营计划 ==========
            flowKey = multiTerm.getFlowKey();
            if (StringUtils.isBlank(flowKey)) {
                log.warn("[MultiTermRouteHandler] 经营计划 flowKey 为空, sessionId={}", context.getSessionId());
                return BusinessPlanResult.builder().needRetry(false).build();
            }
            // 经营计划执行参数
            String uid = context.getExtendData(ExtendDataParams.UID, String.class);
            inputFacts = new HashMap<>();
            inputFacts.put("uid", uid);
            inputFacts.put("userInput", userInput);
            inputFacts.put("sessionId", context.getSessionId());
            log.info("[MultiTermRouteHandler] 首次执行, flowKey={}", flowKey);
            outputFacts = bizPlanExecuteClient.runBizFlow(flowKey, inputFacts);
            // 首次执行 flowSerial 由 runBizFlow 内部生成，从 outputFacts 中取
            flowSerial = outputFacts.containsKey("bizSerial") ? String.valueOf(outputFacts.get("bizSerial")) : null;
        }

        if (MapUtils.isEmpty(outputFacts)) {
            return BusinessPlanResult.builder().needRetry(false).build();
        }
        // 解析 outputFacts，构建回答内容
        FactsProcessResult<?> factsProcessResult = parseFacts(outputFacts);

        return BusinessPlanResult.builder()
                .answer(factsProcessResult.getAnswer())
                .answerType(factsProcessResult.getAnswerType())
                .flowKey(flowKey)
                .flowSerial(flowSerial)
                .facts(outputFacts)
                .needRetry(factsProcessResult.isNeedRetry())
                .build();
    }

    /**
     * 解析答案
     *
     * @param outputFacts 输出
     * @return 解析结果，包含回答内容和内容筛选模块的 onlyResult
     */
    @SuppressWarnings({"rawtypes"})
    private FactsProcessResult parseFacts(Map<String, Object> outputFacts) {
        // 模块执行类型
        String type = (String) outputFacts.get("type");
        InteractiveModulesEnum modulesEnum = EnumUtils.getEnum(InteractiveModulesEnum.class, type);
        if (modulesEnum == null) {
            log.warn("未找到对应的模块枚举,type:{}", type);
            return FactsProcessResult.builder()
                    .answer(null)
                    .needRetry(false)
                    .build();
        }
        boolean needRetry = false;
        BotMessage<?> botMessage = new BotMessage<>();
        switch (modulesEnum) {
            case REPLY_ACTION:
                botMessage = getTextMessage(outputFacts);
                break;
            case CONFIRMATION_OF_INFORMATION:
                botMessage = getConfirmationMessage(outputFacts);
                break;
            case COLLECT_WORD_SLOTS:
                botMessage = getWordSlotMessage(outputFacts);
                break;
            case CONTENT_FILTERING:
                ContentSelectSdkBO contentSelectSdkBO = JSON.parseObject(JSON.toJSONString(outputFacts.get("contentSelectSdkBO")), ContentSelectSdkBO.class);
                BotOptionsPayload botOptions = JSON.parseObject(outputFacts.get(ORDERS_LIST).toString(), BotOptionsPayload.class);
                botMessage = BotMessage.<BotOptionsPayload>builder()
                        .messageType(MessageType.BOT_OPTIONS.toString())
                        .messageDetail(botOptions)
                        .build();
                if (CollectionUtils.size(botOptions.getOptions()) == 1 && "2".equals(contentSelectSdkBO.getOnlyResult())) {
                    needRetry = true;
                }
                break;
            default:
                break;
        }

        return FactsProcessResult.builder()
                .answer(botMessage.getMessageDetail())
                .answerType(botMessage.getMessageType())
                .needRetry(needRetry)
                .build();
    }

    /**
     * 词槽信息
     *
     * @param outputFacts facts
     * @return {@link BotMessage }<{@link ? }>
     */
    private BotMessage<?> getWordSlotMessage(Map<String, Object> outputFacts) {
        // 词槽解析
        CollectWordBO collectWordBO = JSON.parseObject(JSON.toJSONString(outputFacts.get("collectWordBO")), CollectWordBO.class);
        // 词槽话术
        String wordSlotsSpeech = collectWordBO.getWordSlotsSpeech();
        // 对应词槽
        String collectedWordSlots = collectWordBO.getCollectedWordSlots();
        // 查询词槽相关信息
        CoreSlotModelDto coreSlotModelDto = kfAiRobotService.getCoreSlotByName(collectedWordSlots);
        if (coreSlotModelDto == null) {
            return BotMessage.<BotFormPayload>builder()
                    .messageType(MessageType.BOT_FORM.toString())
                    .messageDetail(null)
                    .build();
        }
        boolean enumable = false;
        List<String> options = Lists.newArrayList();
        String regex = null;
        if ("1".equals(coreSlotModelDto.getIsEnum())) {
            enumable = true;
            List<CoreWord> coreWordList = kfAiRobotService.getCoreWordByModelId(coreSlotModelDto.getFirstDictId());
            for (CoreWord coreWord : coreWordList) {
                options.add(coreWord.getWord());
            }
        } else if ("0".equals(coreSlotModelDto.getIsEnum())){
            regex = coreSlotModelDto.getRegular();
        }

        BotFormPayload botForm = BotFormPayload.builder()
                .guideText(wordSlotsSpeech)
                .enumable(enumable)
                .options(options)
                .regex(regex)
                .build();
        return BotMessage.<BotFormPayload>builder()
                .messageType(MessageType.BOT_FORM.toString())
                .messageDetail(botForm)
                .build();
    }

    /**
     * 文本消息
     *
     * @param outputFacts facts
     * @return {@link BotMessage }<{@link ? }>
     */
    private BotMessage<?> getTextMessage(Map<String, Object> outputFacts) {
        ReplySdkBO replySdkBO = JSON.parseObject(JSON.toJSONString(outputFacts.get("replySdkBO")), ReplySdkBO.class);
        BotTextPayload botText = BotTextPayload.builder().content(replySdkBO.getReplyContent()).build();
        return BotMessage.<BotTextPayload>builder()
                .messageType(MessageType.BOT_TEXT.toString())
                .messageDetail(botText)
                .build();
    }

    /**
     * 信息确认
     *
     * @param outputFacts facts
     * @return {@link BotMessage }<{@link ? }>
     */
    private BotMessage<?> getConfirmationMessage(Map<String, Object> outputFacts) {
        InfoConfirmSdkBO infoConfirmSdkBO = JSON.parseObject(JSON.toJSONString(outputFacts.get("infoConfirmSdkBO")), InfoConfirmSdkBO.class);
        BotFormPayload botForm = BotFormPayload.builder()
                .guideText(infoConfirmSdkBO.getInformationDisplayModule())
                .enumable(true)
                .options(Lists.newArrayList("确认", "不确认"))
                .build();
        return BotMessage.<BotFormPayload>builder()
                .messageType(MessageType.BOT_FORM.toString())
                .messageDetail(botForm)
                .build();
    }


}
