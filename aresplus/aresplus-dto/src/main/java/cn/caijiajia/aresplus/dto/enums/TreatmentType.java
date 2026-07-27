package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Auther: xiaqun
 * @Description:
 * @Date: 15:32 2021/2/27
 */
public enum TreatmentType implements EnumMessage {

    @ApiModelProperty("诉讼")
    LITIGATION,
    @ApiModelProperty("仲裁")
    ARBITRATION,
}
