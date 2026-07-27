package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 切换工作手机卡槽请求
 * <p>用于在双卡双待场景下，切换当前使用的 SIM 卡槽</p>
 *
 * @author huchenxi
 * @since 2026-02-25
 */
@Data
public class ChangeWorkPhoneSimSlotReq {

    /**
     * 目标卡槽(1/2)
     */
    @ApiModelProperty(value = "目标卡槽(1/2)", required = true, example = "2")
    @NotNull(message = "目标卡槽不能为空")
    private Integer targetSimSlot;
}
