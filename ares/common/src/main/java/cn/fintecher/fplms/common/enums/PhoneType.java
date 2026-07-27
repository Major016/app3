package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author
 * Created by huyanmin on 2018/7/6.
 * 电话类型
 */
public enum PhoneType implements EnumMessage {
    //手机
    @ApiModelProperty("手机")
    MOBILE,
    @ApiModelProperty("住宅电话")
    HOME_PHONE,
    @ApiModelProperty("单位电话")
    OFFICE_PHONE,
    @ApiModelProperty("未知")
    UNKNOWN {
        @Override
        public String getMessageKey(Enum<?> e) {
            return "common.unknown";
        }
    }
}
