package cn.caijiajia.collection.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * ReductionAmtReq
 *
 * @author shijianpeng
 */
@Data
public class ReductionAmtReq {
    @ApiModelProperty(value = "用户Id")
    @NotNull(message = "用户Id不能为空")
    private Long userId;
    @ApiModelProperty(value = "客户uid")
    @NotBlank(message = "客户uid不能为空")
    private String uid;
    @ApiModelProperty(value = "调整类型:普通减免,特殊减免")
    @NotBlank(message = "调整类型不能为空")
    private String adjustType;
}
