package cn.caijiajia.collection.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 减免额度策略执行请求
 *
 * @author shijianpeng
 */
@ApiModel(description = "减免额度策略执行请求")
@Data
public class ReductionStrategyReq implements Serializable {
    private static final long serialVersionUID = -1837519880824303220L;
    // 客户信息
    @ApiModelProperty(value = "客户Uid")
    @NotBlank(message = "客户Uid不能为空")
    private String uid;
    @ApiModelProperty(value = "调整分类")
    @NotBlank(message = "调整分类不能为空")
    private String adjustType;
    @ApiModelProperty(value = "调整范围")
    @NotBlank(message = "调整范围不能为空")
    private String adjustExceed;
    @ApiModelProperty(value = "AO侧客户最大可减免金额")
    private Integer aoUidMaxAdjustAmount;

    // 发起人信息
    @ApiModelProperty(value = "发起人类型: CUSTOMER-客服")
    private String submitRefer;
    @ApiModelProperty(value = "贷后经办Id")
    private Long handlerId;
    @ApiModelProperty(value = "O系统用户Uid")
    private String oSystemUserUid;
}
