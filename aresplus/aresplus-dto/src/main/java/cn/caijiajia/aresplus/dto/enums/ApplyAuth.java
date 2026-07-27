package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 审批权限
 *
 * @author shijianpeng
 */
public enum ApplyAuth implements EnumMessage {
    @ApiModelProperty("该角色所在机构及子机构")
    DEPARTMENT,
    @ApiModelProperty("仅角色")
    ROLE,
}
