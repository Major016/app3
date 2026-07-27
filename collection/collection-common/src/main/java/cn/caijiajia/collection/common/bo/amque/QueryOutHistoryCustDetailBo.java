package cn.caijiajia.collection.common.bo.amque;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QueryOutHistoryCustDetailBo {

    @ApiModelProperty("批次号")
    public String batchCode;

    @ApiModelProperty("委外状态")
    public String status;

    @ApiModelProperty("委外时逾期天数")
    public Integer overduePeriod;

    @ApiModelProperty("委外时贷款总额")
    public BigDecimal allActualAmount;

    @ApiModelProperty("外包公司")
    public String unitName;

    @ApiModelProperty("委外开始日期")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    public Date confirmOutDate;

    @ApiModelProperty("计划收回日期")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    public Date endDate;

    @ApiModelProperty("实际收回日期")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    public Date settleDate;

    @ApiModelProperty("批次手别")
    public String batchCount;

    @ApiModelProperty("人工标识")
    public String manualFlag;

}
