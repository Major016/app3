package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Date;

/**
 * 切换工作手机卡槽响应
 * <p>返回切换后的卡槽状态信息，包括当前卡槽和两个卡槽的手机号</p>
 *
 * @author huchenxi
 * @since 2026-02-25
 */
@Data
@AllArgsConstructor
public class ChangeWorkPhoneSimSlotResp {

    /**
     * 当前激活的卡槽(1或2)
     */
    @ApiModelProperty(value = "当前卡槽(1/2)", example = "2")
    private Integer currentSimSlot;

    /**
     * 卡槽1的手机号
     */
    @ApiModelProperty(value = "卡槽1手机号", example = "13800138000")
    private String slot1Phone;

    /**
     * 卡槽2的手机号
     */
    @ApiModelProperty(value = "卡槽2手机号", example = "13900139000")
    private String slot2Phone;

    /**
     * 卡槽切换时间
     */
    @ApiModelProperty(value = "更新时间")
    private Date updatedAt;
}
