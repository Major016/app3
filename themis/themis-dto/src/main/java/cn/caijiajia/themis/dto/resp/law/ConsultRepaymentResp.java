package cn.caijiajia.themis.dto.resp.law;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;


/**
 * The type Consult repayment resp.
 *
 * @author andone1024
 */
@Data
@ApiModel(value = "ConsultRepaymentDetailResp",description = "协商还款明细数据响应实体")
public class ConsultRepaymentResp {

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("协商还款金额(单位:元)")
    private BigDecimal consultTotalAmt;

    @ApiModelProperty("减免金额(单位:元)")
    private BigDecimal exemptionAmt;

    @ApiModelProperty("协商还款前剩余未还本金(单位:元)")
    private BigDecimal lftRepPrc;

    @ApiModelProperty("协商日期")
    @JSONField(format = "yyyy-MM-dd")
    private Date consultDate;

    @ApiModelProperty("协商还款金额占剩余未还本金比例")
    private BigDecimal consultAmtProportion;

    @ApiModelProperty("协商期数")
    private Integer consultTotalPeriods;

    @ApiModelProperty("首期还款日")
    @JSONField(format = "yyyy-MM-dd")
    private Date firstRepayDate;

    @ApiModelProperty("分期明细")
    private List<ConsultRepaymentDetailResp> stageInfos;




}
