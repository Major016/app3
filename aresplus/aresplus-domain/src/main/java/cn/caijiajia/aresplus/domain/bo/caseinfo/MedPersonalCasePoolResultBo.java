package cn.caijiajia.aresplus.domain.bo.caseinfo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 调解个人案件池ResultBo
 *
 * @author 史建鹏
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class MedPersonalCasePoolResultBo extends CaseInfoResultBo {
    @ApiModelProperty(value = "分案时间")
    private Date distributeTime;
    @ApiModelProperty("当天还款金额")
    private BigDecimal todayMoney;
    @ApiModelProperty("渠道客户唯一标识")
    private String channelCustNo;
    @ApiModelProperty("申请人名称")
    private String applyName;
    @ApiModelProperty("申请调解金额（单位：分）")
    private BigDecimal medMoney;
    @ApiModelProperty("调解案件状态：待审核AUDIT,已立案FILING,已过期EXPIRED,已撤案WITHDRAWN,已结案RESOLVED,已拒绝REJECTED,结案审批中RESOLVED_APPLYING,撤案审批中WITHDRAWN_APPLYING")
    private String caseStatus;
    @ApiModelProperty("调解立案日期")
    private Date medFilingDate;
    @ApiModelProperty("调解截至日期")
    private Date medExpiryDate;
}
