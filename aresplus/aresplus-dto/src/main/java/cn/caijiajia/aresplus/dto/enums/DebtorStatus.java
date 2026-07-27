package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author:chengyuanbo
 * @Desc: 债务人情况(失联、能联系但无法见面、已见面)
 * @Date:Create in 17:23 2020/3/11
 */
public enum DebtorStatus implements EnumMessage {
    @ApiModelProperty("失联")
    OUT_OF_CONTACT,
    @ApiModelProperty("能联系但无法见面")
    CAN_NOT_MEET,
    @ApiModelProperty("已见面")
    HAVE_MET
}
