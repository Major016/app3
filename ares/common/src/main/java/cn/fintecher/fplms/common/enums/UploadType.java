package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * UploadType
 * @Description: 申请类型
 */
public enum UploadType implements EnumMessage {
    @ApiModelProperty(value = "覆盖")
    cover,
    @ApiModelProperty(value = "追加")
    addition,
    @ApiModelProperty(value = "删除")
    delete;

    public static UploadType findType(String key) {
        switch (key) {
            case "cover":
                return UploadType.cover;
            case "addition":
                return UploadType.addition;
            case "delete":
                return UploadType.delete;
            default:
                return null;
        }
    }
}
