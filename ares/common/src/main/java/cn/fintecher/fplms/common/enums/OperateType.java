package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author 操作类型
 * Created by chengyuanbo on 2020/11/17
 */
public enum OperateType implements EnumMessage {
    @ApiModelProperty("新增")
    CREATE,
    @ApiModelProperty("修改")
    UPDATE,
    @ApiModelProperty("删除")
    DELETE,
}
