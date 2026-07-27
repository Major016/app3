package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * EntityType
 * @author 实体类型
 * Created by chengyuanbo on 2020/11/17
 */
public enum EntityType implements EnumMessage {
    @ApiModelProperty("A")//按账户催
    A,
    @ApiModelProperty("C")//按客户催
    C,
    @ApiModelProperty("X")//按公司催
    X
}
