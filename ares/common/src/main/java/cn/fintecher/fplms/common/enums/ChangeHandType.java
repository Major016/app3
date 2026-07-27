package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * ChangeHandType
 * @Description 转手标识
 * @Date 2020/11/18 10:37
 **/
public enum ChangeHandType  implements EnumMessage{

    @ApiModelProperty("强制转手")
    FORCE,
    @ApiModelProperty("优先转手")
    FIRST,
    @ApiModelProperty("不设置转手")
    OFF,
    @ApiModelProperty("分给前手")
    PRIOR,
}
