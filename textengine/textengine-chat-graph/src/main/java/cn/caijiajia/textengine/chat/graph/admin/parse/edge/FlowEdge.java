package cn.caijiajia.textengine.chat.graph.admin.parse.edge;

import cn.caijiajia.textengine.chat.graph.admin.parse.result.ValidationError;
import cn.caijiajia.textengine.chat.graph.admin.parse.validation.ValidationContext;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEdgeType;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 流程边抽象父类。
 * <p>
 * 所有 YAML 边类型（!<direct>、!<condition>、!<userSay>）都继承此类。
 * SnakeYAML 通过 TypeDescription 自动将标签映射到对应子类。
 *
 * @author wuyongle
 * @date 2026-05-19
 */
@Data
public abstract class FlowEdge {

    /** 目标节点编码 */
    protected String to;

    /** 边标签（userSay边必填，其他边可选） */
    protected String label;

    /**
     * 获取边类型枚举。
     *
     * @return 边类型枚举
     */
    public abstract FlowEdgeType getEdgeType();

    /**
     * 校验边属性。
     * <p>
     * 默认校验目标节点编码是否为空。
     *
     * @param context 校验上下文
     * @return 校验错误列表
     */
    public List<ValidationError> validate(ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();
        if (to == null || to.trim().isEmpty()) {
            errors.add(ValidationError.error(
                    context.getCurrentPath() + ".to",
                    "边的目标节点不能为空"));
        }
        return errors;
    }

    /**
     * 转换为 JSON 对象。
     * <p>
     * 子类可重写此方法添加特有字段。
     *
     * @return JSON 对象
     */
    public JSONObject toJson() {
        JSONObject json = new JSONObject();
        json.put("type", getEdgeType().getCode());
        json.put("target", to);
        if (label != null) {
            json.put("label", label);
        }
        return json;
    }
}
