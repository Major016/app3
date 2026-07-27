package cn.caijiajia.textengine.common.enums.csflow;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 变量作用域枚举
 * <p>
 * 用于 VAR_CHANGE 事件，标识变量变更的作用域类型。
 *
 * @author shijianpeng
 */
@AllArgsConstructor
@Getter
public enum VarScope {

    VENDOR_PARAM("vendorParam", "随路参数"),
    SLOT("slot", "槽位变量"),
    SVC("svc", "服务变量"),
    ;

    private final String code;
    private final String desc;

    /**
     * 根据 code 获取枚举
     *
     * @param code 枚举 code
     * @return 对应的枚举，未找到时返回 null
     */
    public static VarScope fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (VarScope scope : values()) {
            if (scope.getCode().equals(code)) {
                return scope;
            }
        }
        return null;
    }

    /**
     * 从 title 中解析作用域
     * <p>
     * title 格式为 "scope.path"，如 "vendorParam.uid"、"slot.orderId"、"svc.rVasOrderList.input"
     *
     * @param title 事件标题
     * @return 解析出的作用域，解析失败时返回 null
     */
    public static VarScope parseFromTitle(String title) {
        if (title == null || title.isEmpty()) {
            return null;
        }
        int dotIndex = title.indexOf('.');
        if (dotIndex > 0) {
            String scopeCode = title.substring(0, dotIndex);
            return fromCode(scopeCode);
        }
        return null;
    }
}
