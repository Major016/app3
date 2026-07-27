package cn.caijiajia.textengine.chat.graph.engine.llm;

import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.common.constant.LlmPurpose;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.context.VariableContext;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * LLM 调用请求，仅携带业务语义参数。
 * <p>
 * model、temperature、historySize 等运行参数由 {@link LlmServiceImpl} 从
 * {@link cn.caijiajia.textengine.chat.graph.config.configbean.LlmConfig} 和 per-purpose 配置统一读取，
 * 调用方无需关注。
 *
 * @author AI
 * @date 2026-05-08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LlmRequest {

    /** 调用用途 */
    private LlmPurpose purpose;

    /** 租户编码，用于查找配置中心下发的 LLM 提示词配置 */
    private String tenantCode;

    /** 单轮用户提示词，用于意图分类和参数提取 */
    private String userPrompt;

    /** 对话消息列表 */
    private List<Map<String, String>> messages;

    /**
     * 模板变量映射，用于渲染 systemTemplate 和 userTemplate 中的占位符。
     * <p>
     * 通用占位符：{{userInput}}、{{replyMode}}；
     * 意图分类：{{candidates}}；
     * 参数提取：{{rules}}、{{params}}、{{collectedParams}}；
     * 回复生成：{{prompt}}；
     * 运行时变量根对象：vendorParam、slot、svc。
     * </p>
     */
    private Map<String, Object> templateVariables;

    /**
     * 基于流程执行上下文构造 LLM 模板变量映射。
     * <p>
     * 调用方传入的业务变量会先写入结果，再补充当前帧的
     * vendorParam、slot、svc 三张变量表。
     * 具体路径解析由 LlmServiceImpl 渲染模板时通过 JSONPath 完成。
     * </p>
     *
     * @param variables 调用方已经构造的业务模板变量，可为 null
     * @param context   流程执行上下文，可为 null
     * @return 合并后的模板变量映射
     */
    public static Map<String, Object> buildTemplateVariables(Map<String, Object> variables,
                                                              FlowExecutionContext context) {
        VariableContext variableContext = context == null ? null : context.getVariableContext();
        return buildTemplateVariables(variables, variableContext);
    }

    /**
     * 基于变量上下文构造 LLM 模板变量映射。
     * <p>
     * 运行时变量保留为三张根对象表，避免为深层对象和列表复制大量重复路径。
     * 若调用方传入同名业务变量，以当前变量上下文中的变量表为准。
     * </p>
     *
     * @param variables       调用方已经构造的业务模板变量，可为 null
     * @param variableContext 变量上下文，可为 null
     * @return 合并后的模板变量映射
     */
    public static Map<String, Object> buildTemplateVariables(Map<String, Object> variables,
                                                              VariableContext variableContext) {
        Map<String, Object> mergedVariables = new HashMap<>();
        if (variables != null && !variables.isEmpty()) {
            mergedVariables.putAll(variables);
        }
        if (variableContext == null) {
            return mergedVariables;
        }
        mergedVariables.put(Constants.EXPR_VAR_VENDOR_PARAM, copyVariables(variableContext.getVendorParams()));
        mergedVariables.put(Constants.EXPR_VAR_SLOT, copyVariables(variableContext.getSlotVariables()));
        mergedVariables.put(Constants.EXPR_VAR_SVC, copyVariables(variableContext.getSvcVariables()));
        return mergedVariables;
    }

    /**
     * 复制变量表顶层 Map，避免调用方拿到当前帧变量表的原始引用。
     *
     * @param source 原始变量 Map，可为 null
     * @return 变量表顶层快照 Map
     */
    private static Map<String, Object> copyVariables(Map<String, Object> source) {
        Map<String, Object> snapshot = new HashMap<>();
        if (source != null && !source.isEmpty()) {
            snapshot.putAll(source);
        }
        return snapshot;
    }
}
