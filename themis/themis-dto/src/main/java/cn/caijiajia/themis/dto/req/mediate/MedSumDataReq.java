package cn.caijiajia.themis.dto.req.mediate;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * MedSumDataReq
 */
@Data
@ApiModel(value = "MedSumDataReq",description = "调解案件数据汇总")
public class MedSumDataReq {
    @ApiModelProperty("页面查询条件")
    private MediateCaseInfoQueryReq query;

    @ApiModelProperty("判断是结案还是分案按钮 close:结案，manualDistribute:手工分案")
    private String checkType;
}
