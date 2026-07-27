package cn.fintecher.fplms.service.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 经办信息响应
 *
 * @author shijianpeng
 */
@ApiModel(value = "ReductionUserModel", description = "经办信息响应")
@Data
public class ReductionUserModel implements Serializable {
    private static final long serialVersionUID = -162152380507329213L;
    @ApiModelProperty(value = "经办id")
    private Long handledId;
    @ApiModelProperty(value = "可减免客户数量")
    private Integer canAdjustNum;
    @ApiModelProperty(value = "可减免金额额度(单位：分)")
    private Integer canAdjustAmount;
    @ApiModelProperty(value = "是否可以特殊减免：0 false true 是")
    private Boolean specialFlag;
    @ApiModelProperty(value = "减免推荐系数")
    private String recommendationFactor;
}
