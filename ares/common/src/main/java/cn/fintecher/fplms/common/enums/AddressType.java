package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 地址信息类型
 * @Author:peishouwen
 * @Desc: 地址信息类型(现居住地 / 身份证地址 / 单位地址 / 其他)
 * @Date:Create in 17:23 2018/7/11
 */
public enum AddressType implements EnumMessage {
    @ApiModelProperty("家庭地址")
    HOME,
    @ApiModelProperty("工作地址")
    WORK,
    @ApiModelProperty("户籍地址")
    REGIST,
    @ApiModelProperty("法人地址")
    LEGAL,
    @ApiModelProperty("经营地址")
    MANAGE,
    @ApiModelProperty("送达函地址")
    SEND,
    @ApiModelProperty("其他")
    OTHER {
        @Override
        public String getMessageKey(Enum<?> e) {
            return "common.other";
        }
    }
}
