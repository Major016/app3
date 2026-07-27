package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
  * @Auther: xiaqun
  * @Description: 过期日类型枚举类
  * @Date: 10:05 上午 2020/11/18
  */
public enum ExpireType implements EnumMessage {
    @ApiModelProperty(value = "永久")
    FOREVER,
    @ApiModelProperty(value = "自然月")
    MONTH,
    @ApiModelProperty(value = "日期")
    DATE
}
