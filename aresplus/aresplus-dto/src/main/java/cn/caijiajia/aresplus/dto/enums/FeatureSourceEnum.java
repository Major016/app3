package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author wdy
 * @date 2022-09-14
 */
public enum FeatureSourceEnum implements EnumMessage {

    @ApiModelProperty(value = "内部自有")
    SYSTEM,
    @ApiModelProperty(value = "特征")
    FEATURE_HUB,
    @ApiModelProperty(value = "魔方")
    MAGIC
}
