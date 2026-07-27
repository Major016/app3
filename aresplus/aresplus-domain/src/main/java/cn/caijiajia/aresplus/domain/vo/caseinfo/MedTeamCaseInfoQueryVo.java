package cn.caijiajia.aresplus.domain.vo.caseinfo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 调解团队案件池QueryVo
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class MedTeamCaseInfoQueryVo extends AbstractMutiCaseInfoQueryVo {
    @ApiModelProperty("渠道客户唯一标识【单个】")
    private String channelCustNo;
    @ApiModelProperty("渠道客户唯一标识【批量】")
    private List<String> channelCustNos;
    @ApiModelProperty("申请人名称")
    private String applyName;
    @ApiModelProperty("调解金额最小值：单位元")
    private BigDecimal medMoneyMin;
    @ApiModelProperty("调解金额最大值：单位元")
    private BigDecimal medMoneyMax;
    @ApiModelProperty("调解案件状态：待审核AUDIT,已立案FILING,已过期EXPIRED,已撤案WITHDRAWN,已结案RESOLVED,已拒绝REJECTED,结案审批中RESOLVED_APPLYING,撤案审批中WITHDRAWN_APPLYING")
    private String caseStatus;
    @ApiModelProperty("调解立案日期开始：yyyy-MM-dd")
    private Date medFilingDateStart;
    @ApiModelProperty("调解立案日期结束：yyyy-MM-dd")
    private Date medFilingDateEnd;
    @ApiModelProperty("调解截至日期开始：yyyy-MM-dd")
    private Date medExpiryDateStart;
    @ApiModelProperty("调解截至日期结束：yyyy-MM-dd")
    private Date medExpiryDateEnd;
}
