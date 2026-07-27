package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: chengyuanbo
 * @Date: 2020-03-24 14:39
 * @Description: 法务立案处理方式
 */
public enum LegalHandleType implements EnumMessage {
    @ApiModelProperty("诉讼")
    LAWSUIT,
    @ApiModelProperty("仲裁")
    ARBITRATE
}
