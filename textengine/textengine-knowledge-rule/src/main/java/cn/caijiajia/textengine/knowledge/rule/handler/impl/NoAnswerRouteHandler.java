package cn.caijiajia.textengine.knowledge.rule.handler.impl;

import cn.caijiajia.aibotengine.pojo.dto.PollingPosition;
import cn.caijiajia.aibotengine.pojo.dto.StrategyScriptVO;
import cn.caijiajia.aibotengine.pojo.po.TextRobotStrategyVersion;
import cn.caijiajia.aibotengine.service.StrategyPollingManager;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import cn.caijiajia.textengine.common.domain.ChatMessage;
import cn.caijiajia.textengine.common.enums.OpenAiRoleEnum;
import cn.caijiajia.textengine.common.req.api.ChatCompletionReq;
import cn.caijiajia.textengine.common.resp.api.ChatCompletionResp;
import cn.caijiajia.textengine.core.manage.RedisManage;
import cn.caijiajia.textengine.knowledge.rule.config.RuleConfigs;
import cn.caijiajia.textengine.knowledge.rule.config.dto.NoAnswerCategoryConfig;
import cn.caijiajia.textengine.knowledge.rule.context.enums.KnowledgeType;
import cn.caijiajia.textengine.knowledge.rule.context.enums.MessageType;
import cn.caijiajia.textengine.knowledge.rule.context.knowledge.BaseKnowledge;
import cn.caijiajia.textengine.knowledge.rule.context.msg.BotTextPayload;
import cn.caijiajia.textengine.knowledge.rule.dto.ProcessResult;
import cn.caijiajia.textengine.knowledge.rule.handler.RouteHandler;
import cn.caijiajia.textengine.common.domain.Context;
import cn.caijiajia.textengine.knowledge.rule.persistence.entity.FlowMessage;
import cn.caijiajia.textengine.knowledge.rule.persistence.mapper.FlowMessageMapper;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 未知问路由处理器
 *
 * <p>处理 {@link KnowledgeType#T_NO_ANSWER} 策略。</p>
 * <p>当知识召回的所有知识点匹配度均低于阈值 A 时进入此模式：</p>
 * <ol>
 *   <li>调用大模型识别 ACD 意图（模型、Prompt、ApiKey 均来自配置中心）</li>
 *   <li>根据 ACD 匹配对应话术；识别失败则返回兜底话术</li>
 * </ol>
 * <p>此处理器无需 payload，{@code handle} 方法的 payload 参数始终为 null。</p>
 *
 * @author claude
 * @since 2026-04-08
 */
@Slf4j
@Component
public class NoAnswerRouteHandler implements RouteHandler<BaseKnowledge> {

    @Autowired
    private HttpClientServiceTemplate httpClientServiceTemplate;

    @Autowired
    private StrategyPollingManager pollingManager;

    @Autowired
    private RedisManage redisManage;

    @Autowired
    private RuleConfigs ruleConfigs;

    /**
     * 用于查询历史消息（只读），填充 context.userHisChatMessageList
     */
    @Autowired
    private FlowMessageMapper flowMessageMapper;

    private static final String REDIS_KEY_PREFIX = "textengine:strategy:scripts:";

    @Override
    public KnowledgeType getStrategy() {
        return KnowledgeType.T_NO_ANSWER;
    }

    @Override
    public ProcessResult<?> handle(Context context, BaseKnowledge baseKnowledge) {
        log.info("[NoAnswerRouteHandler] 进入未知问模式, sessionId={}", context.getSessionId());
        if (baseKnowledge == null) {
            return noAnswerResult();
        }
        return handleUnknownQuestion(context, baseKnowledge);
    }

    /**
     * 未知问模式处理
     *
     * @param context       会话上下文
     * @param baseKnowledge 命中知识点（未达阈值）
     * @return 未知问处理结果
     */
    private ProcessResult<?> handleUnknownQuestion(Context context, BaseKnowledge baseKnowledge) {
        try {
            // 1. 调用大模型识别 ACD 意图
            String acdCode = callUnknownQuestionModel(context, baseKnowledge.getUserInput());
            log.info("[NoAnswerRouteHandler] 未知问模型识别结果, acdCode={}", acdCode);

            if (StringUtils.isNotBlank(acdCode)) {
                // 2. 根据 ACD 匹配对应回答
                String answer = getAnswerByAcdCode(acdCode, context.getSessionId());
                if (StringUtils.isBlank(answer)) {
                    return noAnswerResult();
                }
                return ProcessResult.builder()
                        .answer(BotTextPayload.builder().content(answer).build())
                        .answerType(MessageType.BOT_TEXT.name())
                        .intentionType(KnowledgeType.ACD_ANSWER.name())
                        .intentionId(acdCode)
                        .build();
            }
        } catch (Exception e) {
            log.warn("[NoAnswerRouteHandler] 未知问模式处理异常", e);
        }
        // 无法识别 ACD，返回兜底话术
        return noAnswerResult();
    }

    /**
     * 调用大模型识别 ACD 意图
     *
     * <p>model、apiKey、promptTemplate 均从配置中心 {@code textengine_cs_rule_no_answer_config} 读取，
     * 支持不重启服务实时生效。</p>
     *
     * @param context  会话上下文（含历史消息）
     * @param question 用户当前问题
     * @return ACD code，识别失败或配置缺失时返回 null
     */
    private String callUnknownQuestionModel(Context context, String question) {
        NoAnswerCategoryConfig config = ruleConfigs.getNoAnswerCategoryConfig();
        if (config == null) {
            log.warn("[NoAnswerRouteHandler] noAnswerConfig 未配置，跳过 ACD 识别");
            return null;
        }
        if (StringUtils.isAnyBlank(config.getModel(), config.getApiKey(), config.getPromptTemplate())) {
            log.warn("[NoAnswerRouteHandler] noAnswerConfig 中 model/apiKey/promptTemplate 存在空值，跳过 ACD 识别");
            return null;
        }

        String hisMessage = "";
        List<ChatMessage> userHisChatMessageList = getUserHisChatMessageList(context.getSessionId());
        if (CollectionUtils.isNotEmpty(userHisChatMessageList)) {
            hisMessage = userHisChatMessageList.stream().map(ChatMessage::getContent).collect(Collectors.joining("\n"));
        }
        // 用用户问题填充 Prompt 模板
        String content = config.getPromptTemplate().replace("{{question}}", question).replace("{{context}}", hisMessage);
        // 历史消息拼接（最多取最近 N 轮，避免超 token）
        List<ChatCompletionReq.Message> messages = new ArrayList<>();
        // 追加历史消息（保留上下文，有助于模型更准确地判断意图）
        // 追加当前用户问题
        messages.add(ChatCompletionReq.Message.builder()
                .role("user")
                .content(content)
                .build());

        Map<String, String> httpHeaders = new HashMap<>();
        httpHeaders.put("Authorization", "Bearer " + config.getApiKey());

        ChatCompletionReq chatCompletionReq = ChatCompletionReq.builder()
                .model(config.getModel())
                .messages(messages)
                .stream(false)
                .build();

        try {
            String postJson = httpClientServiceTemplate.doPostJson("llmgateway", "/llmgateway/chat/completions",
                    JSON.toJSONString(chatCompletionReq), httpHeaders, MediaType.parse("application/json"));

            ChatCompletionResp chatCompletionResp = JSON.parseObject(postJson, ChatCompletionResp.class);
            String modelResponse = chatCompletionResp.getChoices().get(0).getMessage().getContent();

            // 解析模型输出 JSON，提取意图路径
            JSONObject jsonObject = JSON.parseObject(modelResponse);
            String intention = jsonObject.getString("intention");

            if (StringUtils.isBlank(intention)) {
                log.warn("[NoAnswerRouteHandler] 意图字段为空，模型输出：{}", postJson);
                return null;
            }

            // 将"还款/提前还款/如何提前还款"转换为"还款-提前还款-如何提前还款"，与映射表格式对齐
            String acdName = intention.replace("/", "-");

            // 从配置中心映射表中查找对应的英文 code
            Map<String, String> intentCodeMapping = config.getIntentCodeMapping();
            if (intentCodeMapping == null || intentCodeMapping.isEmpty()) {
                log.warn("[NoAnswerRouteHandler] intentCodeMapping 未配置，无法映射意图代码");
                return null;
            }
            String acdCode = intentCodeMapping.getOrDefault(acdName, "");
            if (acdCode.isEmpty()) {
                // 意图无映射时记录 WARN，便于运营同学发现新意图类目并补充映射
                log.warn("[NoAnswerRouteHandler] 意图名称[{}]未找到对应代码，请检查 intentCodeMapping 是否需要更新", acdName);
            }
            return acdCode;

        } catch (Exception e) {
            log.warn("[NoAnswerRouteHandler] 调用大模型识别 ACD 异常", e);
        }
        return null;
    }

    /**
     * 从 flow_message 表查询历史消息，填充 context.userHisChatMessageList
     * <p>按会话ID查询历史消息（排除当前消息），按时间升序排列，
     * 将 source=C（用户发送）映射为 role=user，source=U（机器人发送）映射为 role=assistant。</p>
     *
     * @param sessionId 会话id
     * @return {@link List }<{@link ChatMessage }>
     */
    private List<ChatMessage> getUserHisChatMessageList(String sessionId) {
        Condition<FlowMessage> condition = new Condition<>(FlowMessage.class);
        condition.and()
                .andEqual(FlowMessage::getSessionId, sessionId);
        Hints<FlowMessage> hints = new Hints<>();
        hints.addSort("id", Direction.ASC);
        List<FlowMessage> historyMessages = flowMessageMapper.findAllByConditionHints(condition, hints);
        if (CollectionUtils.isEmpty(historyMessages)) {
            return new ArrayList<>();
        }
        return historyMessages.stream()
                .map(msg -> {
                    // source=C 表示用户发送 → role=user；source=U 表示机器人发送 → role=assistant
                    String role = "C".equals(msg.getSource())
                            ? OpenAiRoleEnum.USER.getRoleValue()
                            : OpenAiRoleEnum.ASSISTANT.getRoleValue();
                    return ChatMessage.builder()
                            .role(role)
                            .content(msg.getContent())
                            .build();
                })
                .toList();
    }

    /**
     * 根据 ACD 代码获取对应回答话术
     *
     * @param acdCode   ACD 代码
     * @param sessionId 会话 ID
     * @return 对应的回答话术，不存在时返回 null
     */
    private String getAnswerByAcdCode(String acdCode, String sessionId) {
        StrategyScriptVO script = getNextScriptByPolling(acdCode, sessionId);
        return Optional.ofNullable(script).map(StrategyScriptVO::getContent).orElse(null);
    }

    /**
     * 通过轮询获取下一个话术脚本
     *
     * @param acdCode   ACD 代码
     * @param sessionId 会话编号
     * @return 当前轮到的话术脚本，不存在时返回 null
     */
    private StrategyScriptVO getNextScriptByPolling(String acdCode, String sessionId) {
        log.info("[NoAnswerRouteHandler] 轮询查询话术, acdCode={}, sessionId={}", acdCode, sessionId);

        // 1. 查询完整话术列表（优先缓存）
        String redisOpsValue = redisManage.getRedisOpsValue(REDIS_KEY_PREFIX + acdCode);
        if (StringUtils.isBlank(redisOpsValue)) {
            log.warn("[NoAnswerRouteHandler] 话术缓存为空, acdCode={}", acdCode);
            return null;
        }
        TextRobotStrategyVersion strategyVersion = JSON.parseObject(redisOpsValue, TextRobotStrategyVersion.class);
        List<StrategyScriptVO> scriptVoList = JSON.parseArray(strategyVersion.getScripts(), StrategyScriptVO.class);
        if (scriptVoList == null || scriptVoList.isEmpty()) {
            log.warn("[NoAnswerRouteHandler] 话术列表为空,无法轮询, acdCode={}", acdCode);
            return null;
        }

        // 2. 获取当前轮询位置
        PollingPosition position = pollingManager.getPosition(sessionId, acdCode);

        // 3. 首次进入则初始化轮询位置
        if (position == null) {
            log.info("[NoAnswerRouteHandler] 首次轮询,初始化轮询位置, sessionId={}, acdCode={}", sessionId, acdCode);
            position = pollingManager.initPosition(sessionId, acdCode, scriptVoList.size());
        }

        // 4. 话术列表更新时重置轮询位置，避免索引错位
        if (position.getTotalScripts() != scriptVoList.size()) {
            log.warn("[NoAnswerRouteHandler] 话术列表已更新,重置轮询位置, sessionId={}, acdCode={}, oldTotal={}, newTotal={}",
                    sessionId, acdCode, position.getTotalScripts(), scriptVoList.size());
            position = pollingManager.resetPosition(sessionId, acdCode, scriptVoList.size());
        }

        // 5. 获取当前位置的话术（防御性边界检查）
        int currentIndex = position.getCurrentIndex();
        if (currentIndex >= scriptVoList.size()) {
            log.warn("[NoAnswerRouteHandler] 轮询位置越界,重置为0, sessionId={}, acdCode={}, currentIndex={}, totalScripts={}",
                    sessionId, acdCode, currentIndex, scriptVoList.size());
            currentIndex = 0;
        }
        StrategyScriptVO currentScript = scriptVoList.get(currentIndex);

        // 6. 更新轮询位置（循环递增）
        int nextIndex = (currentIndex + 1) % scriptVoList.size();
        pollingManager.updatePosition(sessionId, acdCode, nextIndex, currentScript.getScriptCode());

        log.info("[NoAnswerRouteHandler] 轮询话术成功, sessionId={}, acdCode={}, currentIndex={}, scriptCode={}, nextIndex={}",
                sessionId, acdCode, currentIndex, currentScript.getScriptCode(), nextIndex);

        // 7. 返回当前话术
        return currentScript;
    }


    /**
     * 无答案结果
     *
     * @return {@link ProcessResult }<{@link ? }>
     */
    public ProcessResult<BotTextPayload> noAnswerResult() {
        String noAnswerScript = ruleConfigs.getNoAnswerScript();
        return ProcessResult.<BotTextPayload>builder()
                .answer(BotTextPayload.builder().content(noAnswerScript).build())
                .answerType(MessageType.BOT_TEXT.name())
                .intentionType(KnowledgeType.T_NO_ANSWER.name())
                .intentionId("NOT_FOUND")
                .build();
    }
}
