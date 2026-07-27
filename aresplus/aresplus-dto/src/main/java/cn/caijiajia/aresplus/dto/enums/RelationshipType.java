package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * Created by wugq on 2021/2/26 13:46
 */

public enum RelationshipType implements EnumMessage {
    //本人
    @ApiModelProperty(value = "本人")
    SELF("本人"),
    @ApiModelProperty(value = "父母")
    PARENT("父母"),
    @ApiModelProperty(value = "配偶")
    SPOUSE("配偶"),
    @ApiModelProperty(value = "子女")
    CHILDREN("子女"),
    @ApiModelProperty(value = "其他联系人")
    KINSMAN("其他联系人"),
    @ApiModelProperty(value = "同学")
    CLASSMATE("同学"),
    @ApiModelProperty(value = "同事")
    COLLEAGUE("同事"),
    @ApiModelProperty(value = "朋友")
    FRIEND("朋友"),
    @ApiModelProperty(value = "兄弟姐妹")
    BROTHER("兄弟姐妹"),
    @ApiModelProperty(value = "亲戚")
    RELATIVES("亲戚"),
    @ApiModelProperty("单位")
    OFFICE("单位");
    String value;

    RelationshipType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
