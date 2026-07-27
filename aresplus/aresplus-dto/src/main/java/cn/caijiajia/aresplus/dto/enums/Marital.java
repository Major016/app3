package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author
 * Created by ChenChang on 2018/6/27.
 * <p>
 * 婚姻状况
 */
public enum Marital implements EnumMessage {
    //未婚
    @ApiModelProperty("未婚")
    UNMARRIED,
    @ApiModelProperty("已婚")
    MARRIED,
    @ApiModelProperty("离异")
    MARRIED_END,
    @ApiModelProperty("丧偶")
    MARRIED_DIE,
    @ApiModelProperty("未知")
    UNKNOWN {
        @Override
        public String getMessageKey(Enum<?> e) {
            return "common.unknown";
        }
    }

}