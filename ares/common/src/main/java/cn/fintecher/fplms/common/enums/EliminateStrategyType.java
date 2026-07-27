package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * EliminateStrategyType
 * @Author chengyuanbo
 * @Description 名单剔除策略类型
 * @Date 2020/11/26 10:15
 **/
public enum EliminateStrategyType implements EnumMessage{

    @ApiModelProperty("账户剔除")
    ACCOUNT,
    @ApiModelProperty("客户剔除")
    CUSTOMER
}
