package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * ApplyStatus
 * @Author: jian.li
 * @Description: 审批状态
 * @Date 2018/9/28
 */
public enum ApplyStatus implements EnumMessage {
    //待审批
    @ApiModelProperty(value = "未申请")
    NOTAPPLY,
    @ApiModelProperty(value = "审批中")
    PENDING,
    @ApiModelProperty(value = "审批通过")
    PASS,
    @ApiModelProperty(value = "审批拒绝")
    REJECT,
    @ApiModelProperty(value = "已过期")
    OVERDUE;

    /**
     * findType
     *
     * @param key key
     * @return ApplyStatus
     */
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
