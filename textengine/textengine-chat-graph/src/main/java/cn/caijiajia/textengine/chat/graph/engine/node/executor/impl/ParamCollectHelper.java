package cn.caijiajia.textengine.chat.graph.engine.node.executor.impl;

import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.common.constant.LlmPurpose;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.ParamBinding;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.ParamBindingMode;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.VariableDeclaration;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.context.VariableContext;
import cn.caijiajia.textengine.chat.graph.engine.context.node.CollectedParam;
import cn.caijiajia.textengine.chat.graph.engine.context.node.CollectedParamsSnapshot;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmMessageBuilder;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmRequest;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmResponse;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmService;
import cn.caijiajia.textengine.chat.graph.engine.template.TemplateRenderer;
import cn.caijiajia.textengine.chat.graph.engine.variable.VariablePathResolver;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONException;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 参数采集辅助类，承载 FILL_SLOT 与 CALL_API 共享的参数采集逻辑。
 * <p>
 * 负责初始化参数快照、调用 LLM 提取、更新参数状态、判断是否收齐、
 * 渲染采集提示、处理停留次数。
 * </p>
 *
 * @author AI
 * @since 2026-05-09
 */
@Component
public class ParamCollectHelper {

    /** 日志记录器 */
    private static final Logger log = LoggerFactory.getLogger(ParamCollectHelper.class);

    /** LLM 服务 */
    @Autowired
    private LlmService llmService;

    /** 变量路径解析器 */
    @Autowired
    private VariablePathResolver variablePathResolver;

    /** 模板渲染器 */
    @Autowired
    private TemplateRenderer templateRenderer;

    /** LLM 消息构造器（可为 null，null 时降级使用空消息列表） */
    @Autowired(required = false)
    private LlmMessageBuilder llmMessageBuilder;

    /**
     * 基于 VariableDeclaration 列表初始化参数快照（用于 FILL_SLOT）。
     *
     * @param slots 变量声明列表
     * @return 初始参数快照
     */
    public CollectedParamsSnapshot initFromVariableDeclarations(List<VariableDeclaration> slots) {
        if (slots == null || slots.isEmpty()) {
            return CollectedParamsSnapshot.builder()
                    .params(Collections.emptyList())
                    .allFilled(true)
                    .build();
        }
        List<CollectedParam> params = slots.stream()
                .map(slot -> CollectedParam.builder()
                        .name(slot.getName())
                        .desc(slot.getDesc())
                        .type(slot.getType())
                        .required(true)
                        .status(Constants.PARAM_STATUS_MISSING)
                        .slotKey(slot.getName())
                        .build())
                .collect(Collectors.toList());
        return CollectedParamsSnapshot.builder()
                .params(params)
                .allFilled(false)
                .build();
    }

    /**
     * 基于 ParamBinding 列表中的 COLLECT 模式参数初始化快照（用于 CALL_API）。
     *
     * @param paramBindings 参数绑定列表
     * @return 仅包含 COLLECT 参数的快照
     */
    public CollectedParamsSnapshot initFromCollectBindings(List<ParamBinding> paramBindings) {
        if (paramBindings == null || paramBindings.isEmpty()) {
            return CollectedParamsSnapshot.builder()
                    .params(Collections.emptyList())
                    .allFilled(true)
                    .build();
        }
        List<CollectedParam> params = paramBindings.stream()
                .filter(b -> ParamBindingMode.COLLECT.equals(b.getMode()))
                .map(b -> CollectedParam.builder()
                        .name(b.getName())
                        .desc(b.getName())
                        .type("string")
                        .required(true)
                        .status(Constants.PARAM_STATUS_MISSING)
                        .slotKey(b.getName())
                        .build())
                .collect(Collectors.toList());
        boolean allFilled = params.isEmpty();
        return CollectedParamsSnapshot.builder()
                .params(params)
                .allFilled(allFilled)
                .build();
    }

    /**
     * 从 JSON 字符串恢复参数快照，反序列化失败时返回 null。
     *
     * @param json JSON 字符串
     * @return 恢复的参数快照，失败时返回 null
     */
    public CollectedParamsSnapshot restoreFromJson(String json) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            return JSON.parseObject(json, CollectedParamsSnapshot.class);
        } catch (JSONException e) {
            log.warn("反序列化 collectedParams 失败，将重新初始化: JSONException");
            return null;
        }
    }

    /**
     * 调用 LLM 提取缺失参数并生成话术回复（新版，支持历史消息和话术模式）。
     * <p>
     * 构造 LLM 请求时包含：
     * <ul>
     *   <li>purpose = PARAM_EXTRACTION</li>
     *   <li>tenantCode 来自流程上下文</li>
     *   <li>userPrompt 包含 collectPrompt、replyMode 与最近历史消息</li>
     * </ul>
     * LLM 调用失败（response null / success=false / extracted null）时，
     * 返回 {@link ParamCollectResult} 保留原快照和 response.reply（如有），llmSuccess=false。
     * 调用成功时使用 extracted 更新快照，返回更新后快照 + response.reply + llmSuccess=true。
     * </p>
     *
     * @param snapshot        当前参数快照
     * @param variableContext 变量上下文
     * @param collectPrompt   采集提示模板
     * @param writeToSlot     是否同步写入 slot 变量
     * @param context         流程执行上下文（用于获取历史消息）
     * @param replyMode       话术模式（followUp / final），写入 userPrompt 以影响 LLM 语气
     * @return 参数采集结果，包含快照、LLM 回复文本和调用是否成功
     */
    public ParamCollectResult extractAndUpdate(CollectedParamsSnapshot snapshot,
                                               VariableContext variableContext,
                                               String collectPrompt,
                                               boolean writeToSlot,
                                               FlowExecutionContext context,
                                               String replyMode) {
        if (snapshot == null || snapshot.getParams() == null || snapshot.isAllFilled()) {
            return ParamCollectResult.builder()
                    .snapshot(snapshot)
                    .replyText(null)
                    .llmSuccess(false)
                    .build();
        }

        // 通过 LlmMessageBuilder 获取历史消息，null 时降级为空列表
        List<Map<String, String>> messages;
        if (llmMessageBuilder != null) {
            messages = llmMessageBuilder.buildRecentHistoryMessages(context, null);
        } else {
            messages = Collections.emptyList();
        }

        LlmRequest request = LlmRequest.builder()
                .purpose(LlmPurpose.PARAM_EXTRACTION)
                .tenantCode(context == null ? null : context.getTenantCode())
                .userPrompt(buildExtractUserPrompt(collectPrompt, replyMode, snapshot, context))
                .messages(messages)
                .build();
        LlmResponse response = llmService.extractParams(request);

        // LLM 调用失败：保留原快照，带上 reply（如有），标记 llmSuccess=false
        if (response == null || !response.isSuccess() || response.getExtracted() == null) {
            String replyText = response != null ? response.getReply() : null;
            return ParamCollectResult.builder()
                    .snapshot(snapshot)
                    .replyText(replyText)
                    .llmSuccess(false)
                    .build();
        }

        // LLM 调用成功：使用 extracted 更新快照
        CollectedParamsSnapshot updatedSnapshot = updateSnapshot(
                snapshot, response.getExtracted(), writeToSlot, variableContext);

        return ParamCollectResult.builder()
                .snapshot(updatedSnapshot)
                .replyText(response.getReply())
                .llmSuccess(true)
                .build();
    }

    /**
     * 调用 LLM 提取缺失参数并更新参数快照（旧版兼容方法）。
     * <p>
     * 委托新版重载方法执行 LLM 提取，context 和 replyMode 使用默认值 null。
     * 对于 FILL_SLOT 节点，提取成功的值同时写入 slot 变量；
     * 对于 CALL_API 的 COLLECT 参数，值仅保存在快照中不写入 slot。
     * </p>
     *
     * @param snapshot        当前参数快照
     * @param variableContext 变量上下文
     * @param collectPrompt   采集提示模板
     * @param writeToSlot     是否同步写入 slot 变量
     * @return 更新后的参数快照
     */
    public CollectedParamsSnapshot extractAndUpdate(CollectedParamsSnapshot snapshot,
                                                     VariableContext variableContext,
                                                     String collectPrompt,
                                                     boolean writeToSlot) {
        ParamCollectResult result = extractAndUpdate(
                snapshot, variableContext, collectPrompt, writeToSlot, null, null);
        return result.getSnapshot();
    }

    /**
     * 使用 LLM 提取的参数值更新参数快照，并可选同步写入 slot 变量。
     * <p>
     * 遍历快照中所有参数，对状态为 MISSING 且在 extracted 中包含对应 key 的参数：
     * 将其状态更新为 FILLED，记录提取值。若 writeToSlot 为 true 且 slotKey 非空，
     * 同步写入 variableContext 的 slot 变量中。
     * </p>
     *
     * @param snapshot        当前参数快照
     * @param extracted       从 LLM 提取到的参数键值对
     * @param writeToSlot     是否同步写入 slot 变量
     * @param variableContext 变量上下文
     * @return 更新后的参数快照
     */
    private CollectedParamsSnapshot updateSnapshot(CollectedParamsSnapshot snapshot,
                                                    Map<String, Object> extracted,
                                                    boolean writeToSlot,
                                                    VariableContext variableContext) {
        List<CollectedParam> updatedParams = new ArrayList<>();
        boolean allFilled = true;

        for (CollectedParam param : snapshot.getParams()) {
            if (Constants.PARAM_STATUS_FILLED.equals(param.getStatus())) {
                updatedParams.add(param);
                continue;
            }
            if (extracted.containsKey(param.getName())) {
                Object value = extracted.get(param.getName());
                CollectedParam filled = CollectedParam.builder()
                        .name(param.getName())
                        .desc(param.getDesc())
                        .type(param.getType())
                        .required(param.isRequired())
                        .status(Constants.PARAM_STATUS_FILLED)
                        .value(value)
                        .slotKey(param.getSlotKey())
                        .build();
                updatedParams.add(filled);
                if (writeToSlot && param.getSlotKey() != null) {
                    variableContext.setSlotVariable(param.getSlotKey(), value);
                }
            } else {
                updatedParams.add(param);
                if (param.isRequired()) {
                    allFilled = false;
                }
            }
        }

        return CollectedParamsSnapshot.builder()
                .params(updatedParams)
                .allFilled(allFilled)
                .build();
    }

    /**
     * 构建参数提取的最终 userPrompt，包含采集任务、参数快照和本轮输入。
     * <p>
     * Qwen JSON mode 要求 prompt 中明确包含 JSON 字样，因此这里显式要求只输出 JSON。
     * </p>
     *
     * @param collectPrompt 采集提示模板原文
     * @param replyMode     话术模式（followUp / final），可为 null
     * @param snapshot      当前参数快照
     * @param context       流程执行上下文
     * @return 组合后的 userPrompt 文本
     */
    private String buildExtractUserPrompt(String collectPrompt,
                                           String replyMode,
                                           CollectedParamsSnapshot snapshot,
                                           FlowExecutionContext context) {
        StringBuilder sb = new StringBuilder();
        if (collectPrompt != null) {
            sb.append(collectPrompt);
        }
        if (replyMode != null) {
            if (sb.length() > 0) {
                sb.append("\n\n");
            }
            sb.append("[replyMode=").append(replyMode).append("]");
        }
        if (sb.length() > 0) {
            sb.append("\n\n");
        }
        sb.append("当前参数快照: ").append(JSON.toJSONString(snapshot));
        String userInput = context == null ? null : context.getUserInput();
        if (StringUtils.isNotBlank(userInput)) {
            sb.append("\n\n本轮用户输入: ").append(userInput);
        }
        sb.append("\n请结合历史对话和本轮用户输入抽取用户明确表达的参数，并只输出 JSON。");
        return sb.toString();
    }

    /**
     * 判断是否有未完成的必填参数。
     *
     * @param snapshot 参数快照
     * @return true 表示所有必填参数已收集完成
     */
    public boolean isAllFilled(CollectedParamsSnapshot snapshot) {
        return snapshot != null && snapshot.isAllFilled();
    }

    /**
     * 检查停留次数是否超限。
     *
     * @param stayCount    当前停留轮次
     * @param maxStayCount 配置的最大停留次数，null 时使用默认值
     * @return true 表示已超限
     */
    public boolean isStayCountExceeded(int stayCount, Integer maxStayCount) {
        int max = maxStayCount != null ? maxStayCount : Constants.DEFAULT_MAX_STAY_COUNT;
        return stayCount >= max;
    }

    /**
     * 渲染采集提示文本。
     *
     * @param collectPrompt  采集提示模板
     * @param variableContext 变量上下文
     * @return 渲染后的提示文本
     */
    public String renderCollectPrompt(String collectPrompt, VariableContext variableContext) {
        if (collectPrompt == null || collectPrompt.isEmpty()) {
            return "";
        }
        return templateRenderer.render(collectPrompt, variableContext);
    }

    /**
     * 解析 REF/LITERAL/COLLECT 模式的参数绑定，组装为调用参数 Map。
     *
     * @param paramBindings  参数绑定列表
     * @param snapshot       已采集的参数快照（用于 COLLECT 参数取值）
     * @param variableContext 变量上下文（用于 REF 参数取值）
     * @return 组装完成的参数 Map
     */
    public Map<String, Object> resolveParamBindings(List<ParamBinding> paramBindings,
                                                     CollectedParamsSnapshot snapshot,
                                                     VariableContext variableContext) {
        if (paramBindings == null || paramBindings.isEmpty()) {
            return new HashMap<>();
        }
        Map<String, Object> result = new HashMap<>();
        for (ParamBinding binding : paramBindings) {
            Object value = resolveSingleBinding(binding, snapshot, variableContext);
            result.put(binding.getName(), value);
        }
        return result;
    }

    /**
     * 解析单个参数绑定。
     *
     * @param binding        参数绑定
     * @param snapshot       已采集参数快照
     * @param variableContext 变量上下文
     * @return 解析后的值
     */
    private Object resolveSingleBinding(ParamBinding binding,
                                         CollectedParamsSnapshot snapshot,
                                         VariableContext variableContext) {
        if (ParamBindingMode.REF.equals(binding.getMode())) {
            return variablePathResolver.resolve(binding.getFrom(), variableContext);
        } else if (ParamBindingMode.LITERAL.equals(binding.getMode())) {
            return binding.getValue();
        } else if (ParamBindingMode.COLLECT.equals(binding.getMode())) {
            return findCollectedValue(binding.getName(), snapshot);
        }
        return null;
    }

    /**
     * 从参数快照中查找已采集的值。
     *
     * @param name     参数名
     * @param snapshot 参数快照
     * @return 已采集的值，未找到返回 null
     */
    private Object findCollectedValue(String name, CollectedParamsSnapshot snapshot) {
        if (snapshot == null || snapshot.getParams() == null) {
            return null;
        }
        return snapshot.getParams().stream()
                .filter(p -> name.equals(p.getName()) && Constants.PARAM_STATUS_FILLED.equals(p.getStatus()))
                .map(CollectedParam::getValue)
                .findFirst()
                .orElse(null);
    }
}
