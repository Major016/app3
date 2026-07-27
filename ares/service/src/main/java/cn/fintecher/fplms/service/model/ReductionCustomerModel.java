package cn.fintecher.fplms.service.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 客户信息响应
 *
 * @author shijianpeng
 */
@ApiModel(value = "ReductionCustomerModel", description = "客户信息响应")
@Data
public class ReductionCustomerModel implements Serializable {
    private static final long serialVersionUID = -3760351065299071428L;
    @ApiModelProperty(value = "客户Uid")
    private String uid;
    @ApiModelProperty(value = "逾期，客户维度最高可减免金额(单位：分)")
    private Integer overdueMaxAmount;
    @ApiModelProperty(value = "当期，客户维度最高可减免金额(单位：分)")
    private Integer currentMaxAmount;
    @ApiModelProperty(value = "整笔，客户维度最高可减免金额(单位：分)")
    private Integer lumpSumMaxAmount;
}
