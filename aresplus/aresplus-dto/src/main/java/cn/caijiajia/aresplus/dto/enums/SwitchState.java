package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;

/**
 * SwitchState
 *
 * @author shijianpeng
 */
@Getter
public enum SwitchState implements EnumMessage {
    /**
     * 开启
     */
    @ApiModelProperty("开启")
    OPEN("开启"),
    /**
     * 关闭
     */
    @ApiModelProperty("关闭")
    CLOSE("关闭"),
    ;

    /**
     * desc
     */
    private final String desc;

    SwitchState(String desc) {
        this.desc = desc;
    }
}