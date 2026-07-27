package cn.caijiajia.textengine.chat.graph.engine.node.param;

import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.common.constant.LlmPurpose;
import cn.caijiajia.textengine.chat.graph.engine.node.config.ParamBinding;
import cn.caijiajia.textengine.chat.graph.engine.node.config.ParamBindingMode;
import cn.caijiajia.textengine.chat.graph.engine.node.config.VariableDeclaration;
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
import cn.caijiajia.textengine.chat.graph.log.event.FlowLogEvent;
import cn.caijiajia.textengine.common.enums.csflow.DebugLogType;
import cn.caijiajia.textengine.common.log.detail.LlmCallDetail;
import cn.caijiajia.textengine.common.log.detail.VarChangeDetail;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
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
                        .desc(b.getDesc() != null ? b.getDesc() : b.getName())
                        .type(b.getType() != null ? b.getType() : "string")
                        .required(b.getRequired() == null || b.getRequired())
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
     * 调用 LLM 提取缺失参数并生成话术回复（新版，支持历史消息和话术模式）。
     * <p>
     * 按 PRD 消息协议构造 LlmRequest，通过 templateVariables 传递
     * {{userInput}}、{{rules}}、{{params}}、{{collectedParams}}、{{replyMode}}，
     * 由 LlmServiceImpl 的 userTemplate 渲染最终 user message。
     * 参数采集节点首轮可能没有本轮输入，此时仍调用 LLM 以生成追问话术。
     * </p>
     *
     * @param snapshot        当前参数快照
     * @param variableContext 变量上下文
     * @param collectPrompt   采集提示模板
     * @param writeToSlot     是否同步写入 slot 变量
     * @param context         流程执行上下文（用于获取历史消息）
     * @param replyMode       话术模式（followUp / final），写入 templateVariables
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
                    .executionLogs(Collections.emptyList())
                    .build();
        }

        List<Map<String, String>> messages;
        if (llmMessageBuilder != null) {
            messages = llmMessageBuilder.buildRecentHistoryMessages(context, null);
        } else {
            messages = Collections.emptyList();
        }

        Map<String, Object> templateVariables = buildExtractTemplateVariables(
                snapshot, variableContext, collectPrompt, replyMode, context);

        LlmRequest request = LlmRequest.builder()
                .purpose(LlmPurpose.PARAM_EXTRACTION)
                .tenantCode(context == null ? null : context.getTenantCode())
                .userPrompt(buildExtractUserPrompt(collectPrompt, replyMode, snapshot, context))
                .messages(messages)
                .templateVariables(templateVariables)
                .build();
        long startTime = System.currentTimeMillis();
        LlmResponse response = llmService.extractParams(request);

        List<FlowLogEvent> llmLogs = new ArrayList<>();
        recordLlmCallLog(llmLogs, response, LlmPurpose.PARAM_EXTRACTION.getCode(),
                System.currentTimeMillis() - startTime);

        if (response == null || !response.isSuccess() || response.getExtracted() == null) {
            String replyText = response != null ? response.getReply() : null;
            return ParamCollectResult.builder()
                    .snapshot(snapshot)
                    .replyText(replyText)
                    .llmSuccess(false)
                    .executionLogs(llmLogs)
                    .build();
        }

        CollectedParamsSnapshot updatedSnapshot = updateSnapshot(
                snapshot, response.getExtracted(), writeToSlot, variableContext, llmLogs, context);
        boolean hasValidExtraction = hasValidExtraction(snapshot, response.getExtracted());

        return ParamCollectResult.builder()
                .snapshot(updatedSnapshot)
                .replyText(response.getReply())
                .llmSuccess(hasValidExtraction)
                .executionLogs(llmLogs)
                .build();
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
                                                   VariableContext variableContext,
                                                   List<FlowLogEvent> logs,
                                                   FlowExecutionContext context) {
        List<CollectedParam> updatedParams = new ArrayList<>();
        boolean allFilled = true;

        for (CollectedParam param : snapshot.getParams()) {
            if (Constants.PARAM_STATUS_FILLED.equals(param.getStatus())) {
                updatedParams.add(param);
                continue;
            }
            if (extracted.containsKey(param.getName())) {
                Object value = extracted.get(param.getName());
                if (!hasExtractedValue(value)) {
                    updatedParams.add(param);
                    if (param.isRequired()) {
                        allFilled = false;
                    }
                    continue;
                }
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
                    if (logs != null) {
                        logs.add(buildVarChangeLog(context, param.getSlotKey(), null, value, "slot"));
                    }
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
     * 构建变量变更日志。
     *
     * @param context 执行上下文
     * @param varPath 变量路径
     * @param newValue 新值
     * @param varSource 变量来源
     * @return 变量变更日志
     */
    private FlowLogEvent buildVarChangeLog(FlowExecutionContext context, String varPath, Object oldValue,
                                           Object newValue, String varSource) {
        return FlowLogEvent.builder()
                .nodeInstanceId(context == null ? null : context.getCurrentNodeInstanceId())
                .nodeCode(context == null ? null : context.getCurrentNodeCode())
                .nodeName(resolveCurrentNodeName(context))
                .nodeType(resolveCurrentNodeType(context))
                .flowCode(context == null ? null : context.getFlowCode())
                .flowName(context == null ? null : context.getFlowName())
                .flowVersion(context == null || context.getFlowVersion() == null ? "" : String.valueOf(context.getFlowVersion()))
                .runMode(context == null || context.getInstanceType() == null ? "" : context.getInstanceType().getCode())
                .seqNo(0)
                .logType(DebugLogType.VAR_CHANGE)
                .title((varSource == null ? "" : varSource) + "." + (varPath == null ? "" : varPath))
                .durationMs(0)
                .logDetail(VarChangeDetail.builder()
                        .oldValue(oldValue == null ? "" : String.valueOf(oldValue))
                        .newValue(newValue == null ? "" : String.valueOf(newValue))
                        .scopePath(varSource == null ? "" : varSource)
                        .varSource(varSource == null ? "" : varSource)
                        .varPath(varPath == null ? "" : varPath)
                        .changeType("SET")
                        .writerType(varSource == null ? "" : varSource)
                        .build())
                .build();
    }

    /**
     * 判断 LLM 提取值是否有效。
     *
     * @param value 提取值
     * @return true 表示值可用于填充参数
     */
    private boolean hasExtractedValue(Object value) {
        if (value == null) {
            return false;
        }
        if (value instanceof CharSequence) {
            return StringUtils.isNotBlank(value.toString());
        }
        if (value instanceof JSONObject) {
            return !((JSONObject) value).isEmpty();
        }
        if (value instanceof JSONArray) {
            return !((JSONArray) value).isEmpty();
        }
        return true;
    }

    /**
     * 判断本次 LLM 返回中是否包含可用于更新缺失参数的有效提取值。
     *
     * @param snapshot 当前参数快照
     * @param extracted LLM 返回的提取结果
     * @return true 表示至少有一个缺失参数获得有效值
     */
    private boolean hasValidExtraction(CollectedParamsSnapshot snapshot, Map<String, Object> extracted) {
        if (snapshot == null || snapshot.getParams() == null || snapshot.getParams().isEmpty()
                || extracted == null || extracted.isEmpty()) {
            return false;
        }
        for (CollectedParam param : snapshot.getParams()) {
            if (param == null || Constants.PARAM_STATUS_FILLED.equals(param.getStatus())) {
                continue;
            }
            if (extracted.containsKey(param.getName()) && hasExtractedValue(extracted.get(param.getName()))) {
                return true;
            }
        }
        return false;
    }

    /**
     * 构建参数提取的模板变量映射。
     * <p>
     * 按 PRD 消息协议，模板变量包含：
     * {{userInput}} - 本轮用户输入
     * {{replyMode}} - 话术模式（followUp/final）
     * {{rules}} - 渲染后的收集规则
     * {{params}} - 待收集参数 JSON 数组
     * {{collectedParams}} - 全量参数当前状态 JSON 数组
     * </p>
     *
     * @param snapshot        当前参数快照
     * @param variableContext 变量上下文
     * @param collectPrompt   采集提示模板
     * @param replyMode       话术模式
     * @param context         流程执行上下文
     * @return 模板变量映射
     */
    private Map<String, Object> buildExtractTemplateVariables(CollectedParamsSnapshot snapshot,
                                                               VariableContext variableContext,
                                                               String collectPrompt,
                                                               String replyMode,
                                                               FlowExecutionContext context) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("userInput", context == null ? "" : StringUtils.defaultString(context.getUserInput()));
        variables.put("replyMode", StringUtils.defaultIfBlank(replyMode, Constants.LLM_REPLY_MODE_FOLLOW_UP));
        variables.put("rules", renderCollectPrompt(collectPrompt, variableContext));

        JSONArray pendingParams = new JSONArray();
        JSONArray collectedParams = new JSONArray();

        if (snapshot != null && snapshot.getParams() != null) {
            for (CollectedParam param : snapshot.getParams()) {
                JSONObject paramMetadata = new JSONObject();
                boolean collected = Constants.PARAM_STATUS_FILLED.equals(param.getStatus());
                paramMetadata.put("key", param.getName());
                paramMetadata.put("type", StringUtils.defaultIfBlank(param.getType(), "string"));
                paramMetadata.put("desc", StringUtils.defaultIfBlank(param.getDesc(), param.getName()));
                paramMetadata.put("collected", collected);
                paramMetadata.put("value", collected ? param.getValue() : null);
                collectedParams.add(paramMetadata);
                if (!collected) {
                    pendingParams.add(paramMetadata);
                }
            }
        }

        variables.put("params", JSON.toJSONString(pendingParams, SerializerFeature.WriteMapNullValue));
        variables.put("collectedParams", JSON.toJSONString(collectedParams, SerializerFeature.WriteMapNullValue));
        return LlmRequest.buildTemplateVariables(variables, variableContext);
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

    /**
     * 记录 LLM 调用日志到指定列表。
     * <p>
     * 日志详情包含按消息协议实际发送的 messages，
     * 符合 PRD 对 LLM debug log 的要求。
     *
     * @param logs       日志收集列表
     * @param response   LLM 响应（含 requestMessages）
     * @param purpose    调用用途
     * @param durationMs 调用耗时（毫秒）
     */
    private void recordLlmCallLog(List<FlowLogEvent> logs, LlmResponse response,
                                    String purpose, long durationMs) {
        boolean success = response != null && response.isSuccess();
        LlmCallDetail.LlmCallDetailBuilder detailBuilder = LlmCallDetail.builder()
                .purpose(purpose)
                .model(response == null ? "" : defaultString(response.getModel()))
                .success(success);
        if (response == null) {
            FlowLogEvent logEvent = FlowLogEvent.builder()
                    .seqNo(logs.size())
                    .flowVersion("")
                    .logType(DebugLogType.LLM_CALL)
                    .title(resolveCallTitle(success, 1, 1))
                    .durationMs((int) durationMs)
                    .logDetail(detailBuilder.attempt(1).maxAttempts(1).build())
                    .build();
            logs.add(logEvent);
            return;
        }
        if (response.getRequestMessages() != null) {
            detailBuilder.request(com.alibaba.fastjson.JSON.toJSONString(response.getRequestMessages()));
        }
        if (response.getContent() != null) {
            detailBuilder.response(response.getContent());
        }

        FlowLogEvent logEvent = FlowLogEvent.builder()
                .seqNo(logs.size())
                .flowVersion("")
                .logType(DebugLogType.LLM_CALL)
                .title(resolveCallTitle(success, 1, 1))
                .durationMs(response.getDurationMs() != null ? response.getDurationMs().intValue() : (int) durationMs)
                .logDetail(detailBuilder.attempt(1).maxAttempts(1).build())
                .build();
        logs.add(logEvent);
    }

    /**
     * 构建外部调用日志标题。
     *
     * @param success 是否成功
     * @param attempt 当前尝试序号
     * @param maxAttempts 最大尝试次数
     * @return 调用日志标题
     */
    private String resolveCallTitle(boolean success, int attempt, int maxAttempts) {
        String title = success ? "成功" : "失败";
        if (maxAttempts <= 1) {
            return title;
        }
        return title + " · 第" + attempt + "次";
    }

    /**
     * 解析当前节点名称。
     *
     * @param context 当前执行上下文
     * @return 节点名称
     */
    private String resolveCurrentNodeName(FlowExecutionContext context) {
        if (context == null || context.getCurrentDefinition() == null || context.getCurrentNodeCode() == null) {
            return "";
        }
        cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode node =
                context.getCurrentDefinition().getNode(context.getCurrentNodeCode());
        return node == null || node.getName() == null ? "" : node.getName();
    }

    /**
     * 解析当前节点类型。
     *
     * @param context 当前执行上下文
     * @return 节点类型
     */
    private String resolveCurrentNodeType(FlowExecutionContext context) {
        return context == null || context.getCurrentNodeType() == null ? "" : context.getCurrentNodeType().getCode();
    }

    /**
     * 获取非空字符串。
     *
     * @param value 原始字符串
     * @return 非空字符串
     */
    private String defaultString(String value) {
        return value == null ? "" : value;
    }
}
