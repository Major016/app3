package cn.caijiajia.aresjob.enums.personMgm;

import cn.caijiajia.aresjob.enums.EnumMessage;
import io.swagger.annotations.ApiModelProperty;

public enum RuleOperateType implements EnumMessage {
    //添加
    @ApiModelProperty("添加")
    PRE_ADD("PRE_ADD"),

    @ApiModelProperty("添加")
    CUSTOMIZE_ADD("CUSTOMIZE_ADD"),
    //删除
    @ApiModelProperty("删除")
    REMOVE("REMOVE");

    private final String name;

    RuleOperateType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
