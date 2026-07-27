package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 案件部门回收类型
 */
public enum RecoveryType implements EnumMessage {
    @ApiModelProperty(value = "回收待分配")
    RECOVERY_WAIT_DISTRIBUTE,
    @ApiModelProperty(value = "委托方回收")
    PRINCIPAL_MANUAL_RECOVERY,
}
