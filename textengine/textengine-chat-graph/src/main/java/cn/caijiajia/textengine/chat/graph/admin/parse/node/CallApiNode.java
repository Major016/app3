package cn.caijiajia.textengine.chat.graph.admin.parse.node;

import cn.caijiajia.textengine.chat.graph.admin.parse.edge.ConditionEdge;
import cn.caijiajia.textengine.chat.graph.admin.parse.edge.FlowEdge;
import cn.caijiajia.textengine.chat.graph.admin.parse.model.ParamBinding;
import cn.caijiajia.textengine.chat.graph.admin.parse.result.ValidationError;
import cn.caijiajia.textengine.chat.graph.admin.parse.validation.ValidationContext;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 调用外部服务节点。
 * <p>
 * 对应 YAML 标签 !<callApi>，用于调用外部 API 服务。
 *
 * @author wuyongle
 * @date 2026-05-19
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CallApiNode extends FlowNode {

    /** 服务标识 */
    private String service;

    /** 异常处理策略：transferToHuman 或 exitFlow（字符串，避免YAML枚举解析问题） */
    private String exceptionHandling;

    /** 异常回复内容 */
    private String exceptionReply;

    /** 服务调用参数列表 */
    private List<ParamBinding> params;

    /** 缺少参数时的采集提示 */
    private String collectPrompt;

    /** 最大停留次数 */
    private Integer maxStayCount;

    @Override
    public FlowNodeType getNodeType() {
        return FlowNodeType.CALL_API;
    }

    @Override
    public List<ValidationError> validate(ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();
        String path = context.getCurrentPath();

        // 基本属性校验
        errors.addAll(validateBasicProps(context));

        // service 必填
        if (service == null || service.trim().isEmpty()) {
            errors.add(ValidationError.error(
                    path + ".service",
                    nodeLabel() + "的service不能为空"));
        }

        // exceptionHandling 校验（必填）
        if (exceptionHandling == null || exceptionHandling.trim().isEmpty()) {
            errors.add(ValidationError.error(
                    path + ".exceptionHandling",
                    nodeLabel() + "的exceptionHandling不能为空"));
        } else if (!"transferToHuman".equals(exceptionHandling) && !"exitFlow".equals(exceptionHandling)) {
            errors.add(ValidationError.error(
                    path + ".exceptionHandling",
                    nodeLabel() + "的exceptionHandling必须为'transferToHuman'或'exitFlow'，当前为'" + exceptionHandling + "'"));
        }

        // exceptionReply 必填
        if (exceptionReply == null || exceptionReply.trim().isEmpty()) {
            errors.add(ValidationError.error(
                    path + ".exceptionReply",
                    nodeLabel() + "的exceptionReply不能为空"));
        }

        // params 校验
        boolean hasCollectParam = false;
        if (params != null) {
            Set<String> paramNames = new HashSet<>();
            for (int i = 0; i < params.size(); i++) {
                ParamBinding param = params.get(i);
                if (param == null) {
                    continue;
                }

                // params.name 唯一性校验
                String paramName = param.getName();
                if (paramName != null && !paramNames.add(paramName)) {
                    errors.add(ValidationError.error(
                            path + ".params[" + i + "].name",
                            nodeLabel() + "的params中名称 '" + paramName + "' 重复"));
                }

                String mode = param.getMode();
                if (mode == null) {
                    continue;
                }

                // mode 有效性校验
                if (!"ref".equals(mode) && !"literal".equals(mode) && !"collect".equals(mode)) {
                    errors.add(ValidationError.error(
                            path + ".params[" + i + "].mode",
                            nodeLabel() + "的参数mode必须为'ref'/'literal'/'collect'，当前为'" + mode + "'"));
                    continue;
                }

                if ("ref".equals(mode)) {
                    String from = param.getFrom();
                    if (from == null || from.trim().isEmpty()) {
                        errors.add(ValidationError.error(
                                path + ".params[" + i + "].from",

                                nodeLabel() + "的参数mode为'ref'时from必填"));
                    }
                } else if ("literal".equals(mode)) {
                    String value = param.getValue();
                    if (value == null || value.trim().isEmpty()) {
                        errors.add(ValidationError.error(
                                path + ".params[" + i + "].value",
                                nodeLabel() + "的参数mode为'literal'时value必填"));
                    }
                } else {
                    hasCollectParam = true;
                    // mode=collect 时禁止 from
                    String from = param.getFrom();
                    if (from != null && !from.trim().isEmpty()) {
                        errors.add(ValidationError.error(
                                path + ".params[" + i + "].from",
                                nodeLabel() + "的参数mode为'collect'时不得配置from"));
                    }
                }
            }
        }

        // 存在 collect 参数时 collectPrompt 必填
        if (hasCollectParam) {
            if (collectPrompt == null || collectPrompt.trim().isEmpty()) {
                errors.add(ValidationError.error(
                        path + ".collectPrompt",
                        nodeLabel() + "存在collect参数时collectPrompt必填"));
            }
            // maxStayCount 校验
            errors.addAll(validateMaxStayCount(context));
        }

        return errors;
    }

    @Override
    protected List<ValidationError> validateEdgeConstraint(
            FlowEdge edge, int index, ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();

        // callApi 节点只能有 condition 边
        if (!(edge instanceof ConditionEdge)) {
            errors.add(ValidationError.error(
                    context.getCurrentPath() + ".edges[" + index + "]",
                    nodeLabel() + "的边必须为condition类型，当前为'" + edge.getEdgeType().getCode() + "'"));
        }

        return errors;
    }

    @Override
    public List<ValidationError> validateEdges(ValidationContext context) {
        List<ValidationError> errors = super.validateEdges(context);
        String path = context.getCurrentPath();

        // 默认分支最多一条
        if (edges != null) {
            long defaultCount = edges.stream()
                    .filter(e -> e instanceof ConditionEdge)
                    .map(e -> (ConditionEdge) e)
                    .filter(ConditionEdge::isDefaultBranch)
                    .count();

            if (defaultCount > 1) {
                errors.add(ValidationError.error(
                        path + ".edges",
                        nodeLabel() + "的默认分支最多一条，当前有" + defaultCount + "条"));
            }
        }

        return errors;
    }

    /**
     * 校验 maxStayCount 字段。
     *
     * @param context 校验上下文
     * @return 校验错误列表
     */
    private List<ValidationError> validateMaxStayCount(ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();
        String path = context.getCurrentPath();

        if (maxStayCount != null && maxStayCount < 1) {
            errors.add(ValidationError.error(
                    path + ".maxStayCount",
                    nodeLabel() + "的maxStayCount必须 ≥ 1，当前为" + maxStayCount));
        }

        return errors;
    }

    @Override
    protected void dispatchTo(cn.caijiajia.textengine.chat.graph.admin.parse.visitor.FlowDefinitionVisitor visitor) {
        visitor.visitCallApiNode(this);
    }

    @Override
    public JSONObject toConfig() {
        JSONObject config = new JSONObject();
        config.put("service", service);
        config.put("exceptionHandling", exceptionHandling);
        config.put("exceptionReply", exceptionReply);
        config.put("params", params);
        config.put("collectPrompt", collectPrompt);
        config.put("maxStayCount", maxStayCount);
        return config;
    }
}
