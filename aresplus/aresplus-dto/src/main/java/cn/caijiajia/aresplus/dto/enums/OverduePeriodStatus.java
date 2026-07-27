package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;

/**
 * @author: qijigui
 * @Date: 2018-11-02 10:01
 * @Description: 逾期状态枚举
 */
@Getter
public enum OverduePeriodStatus implements EnumMessage {
    @ApiModelProperty("M0")
    M0(0, "M0"),
    @ApiModelProperty("M1")
    M1(1, "M1"),
    @ApiModelProperty("M2")
    M2(2, "M2"),
    @ApiModelProperty("M3")
    M3(3, "M3"),
    @ApiModelProperty("M4")
    M4(4, "M4"),
    @ApiModelProperty("M5")
    M5(5, "M5"),
    @ApiModelProperty("M6")
    M6(6, "M6"),
    @ApiModelProperty("M7")
    M7(7, "M7");

    private final Integer code;
    private final String desc;

    OverduePeriodStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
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
