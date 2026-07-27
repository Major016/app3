package cn.caijiajia.aresjob.enums.personMgm;

import cn.caijiajia.aresjob.enums.EnumMessage;
import io.swagger.annotations.ApiModelProperty;

public enum OperateType implements EnumMessage {
    @ApiModelProperty("新增")
    CREATE,
    @ApiModelProperty("修改")
    UPDATE,
    @ApiModelProperty("删除")
    DELETE,
}
