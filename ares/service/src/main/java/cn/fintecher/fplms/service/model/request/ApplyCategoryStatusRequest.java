package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CommonState;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @Author: jian.li
 * @Description: 审批类型设置状态修改Request
 * @Date 2018/10/23
 */
@Data
public class ApplyCategoryStatusRequest {

    @ApiModelProperty(value = "主键ID")
    @NotNull(message = "id.is.required")
    private Long id;

    @ApiModelProperty(value = "状态")
    @NotNull(message = "applyCategory.state.is.required")
    private CommonState commonState;
}
