package cn.caijiajia.textengine.chat.graph.admin.parse.node;

import cn.caijiajia.textengine.chat.graph.admin.parse.edge.FlowEdge;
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
 * 转人工节点。
 * <p>
 * 对应 YAML 标签 !<transferToHuman>，表示转接人工客服。
 * 不允许有出边。
 *
 * @author wuyongle
 * @date 2026-05-19
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TransferToHumanNode extends FlowNode {

    /** 转人工前回复内容 */
    private String reply;

    /** 转人工原因 */
    private String reason;

    /** 转人工携带参数 */
    private List<HumanParam> params;

    @Override
    public FlowNodeType getNodeType() {
        return FlowNodeType.TRANSFER_TO_HUMAN;
    }

    @Override
    public List<ValidationError> validate(ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();
        String path = context.getCurrentPath();

        // 基本属性校验
        errors.addAll(validateBasicProps(context));

        // params 校验：同名参数不允许重复
        if (params != null) {
            Set<String> paramNames = new HashSet<>();
            for (int i = 0; i < params.size(); i++) {
                HumanParam param = params.get(i);
                if (param == null) {
                    continue;
                }
                String paramName = param.getName();
                if (paramName != null && !paramNames.add(paramName)) {
                    errors.add(ValidationError.error(
                            path + ".params[" + i + "].name",
                            nodeLabel() + "的params中名称 '" + paramName + "' 重复"));
                }
            }
        }

        return errors;
    }

    @Override
    public List<ValidationError> validateEdges(ValidationContext context) {
        List<ValidationError> errors = super.validateEdges(context);

        // transferToHuman 节点不允许有出边
        if (edges != null && !edges.isEmpty()) {
            errors.add(ValidationError.error(
                    context.getCurrentPath() + ".edges",
                    nodeLabel() + "不允许有出边"));
        }

        return errors;
    }

    @Override
    protected void dispatchTo(cn.caijiajia.textengine.chat.graph.admin.parse.visitor.FlowDefinitionVisitor visitor) {
        visitor.visitTransferToHumanNode(this);
    }

    @Override
    public JSONObject toConfig() {
        JSONObject config = new JSONObject();
        config.put("reply", reply);
        config.put("reason", reason);
        config.put("params", params);
        return config;
    }

    /**
     * 转人工参数映射。
     *
     * @author wuyongle
     * @date 2026-05-21
     */
    @Data
    public static class HumanParam {

        /** 参数名称 */
        private String name;

        /** 参数来源路径 */
        private String from;
    }
}
