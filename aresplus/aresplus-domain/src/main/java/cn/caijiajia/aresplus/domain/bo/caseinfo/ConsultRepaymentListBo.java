package cn.caijiajia.aresplus.domain.bo.caseinfo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 协商还款列表
 *
 * @author shijianpeng
 */
@Data
public class ConsultRepaymentListBo {
    @ApiModelProperty("协商还款编号")
    private String id;
    @ApiModelProperty("客户号")
    private String caseNumber;
    @ApiModelProperty("渠道客户标识")
    private String channelCustNo;
    @ApiModelProperty("客户姓名")
    private String customerName;
    @ApiModelProperty("申请人名称")
    private String applyName;
    @ApiModelProperty("调解案件状态：待审核AUDIT,已立案FILING,已过期EXPIRED,已撤案WITHDRAWN,已结案RESOLVED,已拒绝REJECTED,结案审批中RESOLVED_APPLYING,撤案审批中WITHDRAWN_APPLYING")
    private String caseStatus;
    @ApiModelProperty("调解立案日期")
    private Date medFilingDate;
    @ApiModelProperty("调解截至日期")
    private Date medExpiryDate;
    @ApiModelProperty("协商还款金额(单位:元)")
    private BigDecimal consultAmt;
    @ApiModelProperty("减免金额(单位:元)")
    private BigDecimal exemptionAmt;
    @ApiModelProperty("协商还款金额占剩余未还本金比例")
    private BigDecimal consultAmtProportion;
    @ApiModelProperty("协商日期")
    private Date consultDate;
    @ApiModelProperty("协商期数")
    private Integer consultPeriods;
    @ApiModelProperty("首期还款日")
    private Date firstRepayDate;
    @ApiModelProperty("还款状态")
    private String repayStatus;
    @ApiModelProperty("创建时间")
    private Date createdAt;
}
