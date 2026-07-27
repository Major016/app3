package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 数据权限类型
 *
 * @author shijianpeng
 */
public enum DataAuthType implements EnumMessage {
    /**
     * 本人
     */
    @ApiModelProperty("本人")
    SELF,
    /**
     * 当前机构及子机构
     */
    @ApiModelProperty("当前机构及子机构")
    DEPARTMENT,
    /**
     * 全部
     */
    @ApiModelProperty("全部")
    ALL
}
