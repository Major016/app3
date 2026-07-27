package cn.fintecher.fplms.service.service.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 催收资源
 *
 * @author shijianpeng
 */
public enum CollectionTypeEnum {
    @ApiModelProperty("全部")
    ALL,
    @ApiModelProperty("电催")
    TEL,
    @ApiModelProperty("委外")
    OUTER,
}
