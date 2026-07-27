package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author: qijigui
 * @Date: 2018-11-02 10:01
 * @Description: 逾期状态枚举
 */
public enum OverduePeriodStatus implements EnumMessage {
    @ApiModelProperty("M0")
    M0(0),
    @ApiModelProperty("M1")
    M1(1),
    @ApiModelProperty("M2")
    M2(2),
    @ApiModelProperty("M3")
    M3(3),
    @ApiModelProperty("M4")
    M4(4),
    @ApiModelProperty("M5")
    M5(5),
    @ApiModelProperty("M6")
    M6(6),
    @ApiModelProperty("M7")
    M7(7);

    private final Integer code;

    OverduePeriodStatus(Integer code){
        this.code = code;
    }

    public Integer getCode() {
        return code;
    }

    /**
     * 根据code查询
     *
     * @param code code
     * @return OverduePeriodStatus
     */
    public static OverduePeriodStatus getByCode(Integer code) {
        for (OverduePeriodStatus status : OverduePeriodStatus.values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
