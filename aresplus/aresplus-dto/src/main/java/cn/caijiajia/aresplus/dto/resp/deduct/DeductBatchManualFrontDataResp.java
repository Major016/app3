package cn.caijiajia.aresplus.dto.resp.deduct;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 全量扣款前置数据响应
 *
 * @author shijianpeng
 */
@ApiModel(description = "全量扣款前置数据响应")
@Data
public class DeductBatchManualFrontDataResp implements Serializable {
    private static final long serialVersionUID = -76866550253388060L;
    @ApiModelProperty("案件数")
    private Long caseCount;
    @ApiModelProperty("最小扣款金额")
    private String deductionMinAmount;
    @ApiModelProperty("最大扣款金额")
    private String deductionMaxAmount;
    @ApiModelProperty(value = "剩余扣款次数")
    private Integer deductLimitLeftCount;
}
