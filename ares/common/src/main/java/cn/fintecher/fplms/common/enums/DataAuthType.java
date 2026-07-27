package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 数据权限类型
 *
 * @author shijianpeng
 */
public enum DataAuthType implements EnumMessage {
    @ApiModelProperty("本人")
    SELF,
    @ApiModelProperty("当前机构及子机构")
    DEPARTMENT,
    @ApiModelProperty("全部")
    ALL
}
