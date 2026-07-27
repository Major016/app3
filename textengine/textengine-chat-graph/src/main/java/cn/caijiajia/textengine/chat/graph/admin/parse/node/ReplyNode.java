package cn.caijiajia.textengine.chat.graph.admin.parse.node;

import cn.caijiajia.textengine.chat.graph.admin.parse.edge.FlowEdge;
import cn.caijiajia.textengine.chat.graph.admin.parse.edge.UserSayEdge;
import cn.caijiajia.textengine.chat.graph.admin.parse.result.ValidationError;
import cn.caijiajia.textengine.chat.graph.admin.parse.validation.ValidationContext;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

/**
 * 机器人回复节点。
 * <p>
 * 对应 YAML 标签 !<reply>，支持固定回复和 LLM prompt 回复两种模式。
 *
 * @author wuyongle
 * @date 2026-05-19
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ReplyNode extends FlowNode {

    /** 回复类型：llm 或 config（字符串，避免YAML枚举解析问题） */
    private String type;

    /** 固定回复内容（type=config 时必填） */
    private String reply;

    /** LLM prompt 内容（type=llm 时必填） */
    private String prompt;

    /** 最大停留次数 */
    private Integer maxStayCount;

    @Override
    public FlowNodeType getNodeType() {
        return FlowNodeType.REPLY;
    }

    @Override
    public List<ValidationError> validate(ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();
        String path = context.getCurrentPath();

        // 基本属性校验
        errors.addAll(validateBasicProps(context));

        // type 必填
        if (type == null || type.trim().isEmpty()) {
            errors.add(ValidationError.error(
                    path + ".type",
                    nodeLabel() + "的type不能为空"));
            return errors;  // type 为空时后续校验无意义
        }

        // type 有效性校验
        if (!"llm".equals(type) && !"config".equals(type)) {
            errors.add(ValidationError.error(
                    path + ".type",
                    nodeLabel() + "的type必须为'llm'或'config'，当前为'" + type + "'"));
            return errors;
        }

        // type=llm 时 prompt 必填
        if ("llm".equals(type)) {
            if (prompt == null || prompt.trim().isEmpty()) {
                errors.add(ValidationError.error(
                        path + ".prompt",
                        nodeLabel() + "的type为'llm'时prompt必填"));
            }
        }

        // type=config 时 reply 必填
        if ("config".equals(type)) {
            if (reply == null || reply.trim().isEmpty()) {
                errors.add(ValidationError.error(
                        path + ".reply",
                        nodeLabel() + "的type为'config'时reply必填"));
            }
        }

        // maxStayCount 校验
        errors.addAll(validateMaxStayCount(context));

        return errors;
    }

    @Override
    protected List<ValidationError> validateEdgeConstraint(
            FlowEdge edge, int index, ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();

        // reply 节点只能有 userSay 边
        if (!(edge instanceof UserSayEdge)) {
            errors.add(ValidationError.error(
                    context.getCurrentPath() + ".edges[" + index + "]",
                    nodeLabel() + "的边必须为userSay类型，当前为'" + edge.getEdgeType().getCode() + "'"));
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

        if (maxStayCount != null) {
            try {
                if (maxStayCount < 1) {
                    errors.add(ValidationError.error(
                            path + ".maxStayCount",
                            nodeLabel() + "的maxStayCount必须 ≥ 1，当前为" + maxStayCount));
                }
            } catch (NumberFormatException e) {
                errors.add(ValidationError.error(
                        path + ".maxStayCount",
                        nodeLabel() + "的maxStayCount必须为整数，当前为'" + maxStayCount + "'"));
            }
        }

        return errors;
    }

    @Override
    protected void dispatchTo(cn.caijiajia.textengine.chat.graph.admin.parse.visitor.FlowDefinitionVisitor visitor) {
        visitor.visitReplyNode(this);
    }

    @Override
    public JSONObject toConfig() {
        JSONObject config = new JSONObject();
        config.put("type", type);
        config.put("reply", reply);
        config.put("prompt", prompt);
        config.put("maxStayCount", maxStayCount);
        return config;
    }
}
