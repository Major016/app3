package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: SunHao
 * @Description: 付款方式枚举类
 * @Date 2018/9/11
 */
public enum PayWay implements EnumMessage {
//对公
    @ApiModelProperty("对公")
    PUBLIC,
    @ApiModelProperty("代扣")
    WITHHOLD,
    @ApiModelProperty("微信")
    WECHAT,
    @ApiModelProperty("支付宝")
    ALIPAY,
    @ApiModelProperty("其他")
    OTHER {
        @Override
        public String getMessageKey(Enum<?> e) {
            return "common.other";
        }
    }
}
