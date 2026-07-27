package cn.caijiajia.aresjob.enums;

import lombok.Getter;

/**
 * 协催分配失败原因
 *
 * @author shijianpeng
 */
@Getter
public enum AssistDistributeErrorEnum {
    // 案件类错误
    /**
     * 案件当前为出催状态
     */
    OUT_COLLECTION("案件当前为出催状态"),
    /**
     * 案件当前停催
     */
    STOP_COLLECTION("案件当前停催"),
    /**
     * 案件当前没有主催经办
     */
    NO_CURRENT_COLLECTOR_ID("案件当前没有主催经办"),

    // 规则码类错误
    /**
     * 该租户协催码未配置
     */
    RULE_CODE_NOT_EXISTS("该租户协催码未配置"),
    /**
     * 该租户协催码当前是禁用状态
     */
    RULE_CODE_DISABLE("该租户协催码当前是禁用状态"),
    /**
     * 该租户协催码算法当前系统不支持
     */
    RULE_CODE_DISTRIBUTION_MODE_NOT_SUPPORT("该租户协催码算法当前系统不支持"),
    /**
     * 无符合该租户规则码要求的人员
     */
    RULE_CODE_HAS_NO_USER("无符合该租户规则码要求的人员"),

    // 算法类错误
    /**
     * 分案算法未分配案件
     */
    ALGORITHM_NO_DISTRIBUTE_CASE("分案算法未分配案件"),
    ;

    private final String desc;

    AssistDistributeErrorEnum(String desc) {
        this.desc = desc;
    }
}
