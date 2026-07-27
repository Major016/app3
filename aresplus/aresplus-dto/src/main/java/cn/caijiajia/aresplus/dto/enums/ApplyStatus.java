package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;

/**
 * @Author: jian.li
 * @Description: 审批状态
 * @Date 2018/9/28
 */
@Getter
public enum ApplyStatus implements EnumMessage {
    //待审批
    @ApiModelProperty(value = "未申请[废弃，不存在历史数据]")
    @Deprecated
    NOTAPPLY("未申请", ""),
    @ApiModelProperty(value = "审批中")
    PENDING("审批中", ""),
    @ApiModelProperty(value = "审批通过")
    PASS("审批通过", "同意"),
    @ApiModelProperty(value = "审批拒绝")
    REJECT("审批拒绝", "拒绝"),
    @ApiModelProperty(value = "已过期")
    OVERDUE("已过期", "过期自动审批");

    /**
     * 状态描述
     */
    private final String desc;
    /**
     * 审批结果
     */
    private final String result;

    ApplyStatus(String desc, String result) {
        this.desc = desc;
        this.result = result;
    }

    public static ApplyStatus findType(String key) {
        switch (key) {
            case "NOTAPPLY":
                return ApplyStatus.NOTAPPLY;
            case "PENDING":
                return ApplyStatus.PENDING;
            case "PASS":
                return ApplyStatus.PASS;
            case "REJECT":
                return ApplyStatus.REJECT;
            case "OVERDUE":
                return ApplyStatus.OVERDUE;
            default:
                return null;
        }
    }

}
