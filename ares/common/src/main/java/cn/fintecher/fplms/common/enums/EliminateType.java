package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * EliminateType
 * @ClassName: EliminateType
 * @Description: 剔除类型
 * @Author: xixi.wang
 * @Date: 2020/12/17 13:52
 * @Version: 1.0
 */
public enum EliminateType implements EnumMessage{

    @ApiModelProperty("规则剔除")
    RULE_ELIMINATE,
    @ApiModelProperty("名单剔除")
    NAME_LIST_ELIMINATE
}
