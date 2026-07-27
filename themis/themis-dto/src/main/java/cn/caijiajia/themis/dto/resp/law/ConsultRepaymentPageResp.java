package cn.caijiajia.themis.dto.resp.law;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;


/**
 * The type Consult repayment page resp.
 *
 * @author andone1024
 */
@Data
@ApiModel(value = "ConsultRepaymentResp",description = "协商还款分页数据响应实体")
public class ConsultRepaymentPageResp {

    @ApiModelProperty("主键id")
    private Long id;

    @ApiModelProperty("审批单号")
    private String approvalNo;

    @ApiModelProperty("批次号")
    private String batchNo;

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("客户uid")
    private String uid;

    @ApiModelProperty("公司简称")
    private String companyShortName;

    @ApiModelProperty("协商还款金额(单位:元)")
    private BigDecimal consultTotalAmt;

    @ApiModelProperty("减免金额(单位:元)")
    private BigDecimal exemptionAmt;

    @ApiModelProperty("协商还款前剩余未还本金(单位:元)")
    private BigDecimal lftRepPrc;

    @ApiModelProperty("协商还款金额占剩余未还本金比例")
    private BigDecimal consultAmtProportion;

    @ApiModelProperty("协商日期")
    @JSONField(format = "yyyy-MM-dd")
    private Date consultDate;

    @ApiModelProperty("协商期数")
    private Integer consultTotalPeriods;

    @ApiModelProperty("首期还款日")
    @JSONField(format = "yyyy-MM-dd")
    private Date firstRepayDate;

    @ApiModelProperty("状态")
    private String repayStatus;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;



}
