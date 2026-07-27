package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author
 * 人际关系
 * Created by ChenChang on 2018/6/28.
 */
public enum Relationship implements EnumMessage {
    //本人
    @ApiModelProperty(value = "本人")
    SELF,
    @ApiModelProperty(value = "父母")
    PARENT,
    @ApiModelProperty(value = "配偶")
    SPOUSE,
    @ApiModelProperty(value = "子女")
    CHILDREN,
    @ApiModelProperty(value = "其他联系人")
    KINSMAN,
    @ApiModelProperty(value = "同学")
    CLASSMATE,
    @ApiModelProperty(value = "同事")
    COLLEAGUE,
    @ApiModelProperty(value = "朋友")
    FRIEND,
    @ApiModelProperty(value = "兄弟姐妹")
    BROTHER,
    @ApiModelProperty(value = "亲戚")
    RELATIVES,
    @ApiModelProperty("单位")
    OFFICE
}
