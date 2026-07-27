package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

public enum IsUrgentType implements EnumMessage {

    @ApiModelProperty("是")
    YES(1, "是"),

    @ApiModelProperty("否")
    NO(0, "否");



    private Integer code;
    private String desc;


    IsUrgentType(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
