package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;

/**
 * 工单是否加急
 *
 * @author shijianpeng
 */
@Getter
public enum WorkOrderIsUrgent {
    /**
     * 是
     */
    @ApiModelProperty("是")
    YES(1, "是"),
    /**
     * 否
     */
    @ApiModelProperty("否")
    NO(0, "否");

    private final Integer code;
    private final String desc;

    WorkOrderIsUrgent(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据Code获取
     *
     * @param code code
     * @return WorkOrderIsUrgent
     */
    public static WorkOrderIsUrgent getByCode(Integer code) {
        for (WorkOrderIsUrgent workOrderIsUrgent : WorkOrderIsUrgent.values()) {
            if (workOrderIsUrgent.getCode().equals(code)) {
                return workOrderIsUrgent;
            }
        }
        return null;
    }
}
