package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;
/**
 * 停催类型枚举
 * @Description 停催类型枚举
 * @Author chenxy
 * @Date 2018/7/27 11:05
 * @Version V1.0
 **/
public enum WorkOrderContactRelation implements EnumMessage {

    @ApiModelProperty("本人")
    SELF,

    @ApiModelProperty("家属")
    FAMILY,

    @ApiModelProperty("同事")
    COLLEAGUE,

    @ApiModelProperty("其他")
    OTHER,

    @ApiModelProperty("朋友")
    FRIEND;

}
