package cn.caijiajia.aresjob.enums.personMgm;

import cn.caijiajia.aresjob.enums.EnumMessage;
import io.swagger.annotations.ApiModelProperty;

public enum RoleOperateType implements EnumMessage {
    //添加
    @ApiModelProperty("添加")
    ADD("ADD"),
    //覆盖
    @ApiModelProperty("覆盖")
    COVER("COVER"),
    //移除
    @ApiModelProperty("删除")
    DELETE("DELETE");

    private final String name;

    RoleOperateType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
