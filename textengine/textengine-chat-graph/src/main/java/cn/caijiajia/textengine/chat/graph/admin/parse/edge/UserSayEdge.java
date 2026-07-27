package cn.caijiajia.textengine.chat.graph.admin.parse.edge;

import cn.caijiajia.textengine.chat.graph.admin.parse.result.ValidationError;
import cn.caijiajia.textengine.chat.graph.admin.parse.validation.ValidationContext;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEdgeType;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

/**
 * 用户意图边。
 * <p>
 * 对应 YAML 标签 !<userSay>，表示基于用户输入的意图分类跳转。
 *
 * @author wuyongle
 * @date 2026-05-19
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class UserSayEdge extends FlowEdge {

    /** 用户说法示例列表 */
    private List<String> examples;

    @Override
    public FlowEdgeType getEdgeType() {
        return FlowEdgeType.USER_SAY;
    }

    @Override
    public List<ValidationError> validate(ValidationContext context) {
        List<ValidationError> errors = super.validate(context);

        // label 必填
        if (label == null || label.trim().isEmpty()) {
            errors.add(ValidationError.error(
                    context.getCurrentPath() + ".label",
                    "userSay边的label不能为空"));
        }

        return errors;
    }

    @Override
    public JSONObject toJson() {
        JSONObject json = super.toJson();
        if (examples != null) {
            json.put("examples", examples);
        }
        return json;
    }
}
