package cn.caijiajia.aresplus.dto.resp.caseinfo;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 调解全部案件池响应
 *
 * @author shijianpeng
 */
@ApiModel("调解全部案件池响应")
@EqualsAndHashCode(callSuper = true)
@Data
public class MedAllCasePoolResp extends CaseInfoResponse {
    @ApiModelProperty(value = "分案时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date distributeTime;
    @ApiModelProperty("当天还款金额")
    private BigDecimal todayMoney;
    @ApiModelProperty("渠道客户唯一标识")
    private String channelCustNo;
    @ApiModelProperty("申请人名称")
    private String applyName;
    @ApiModelProperty("申请调解金额（单位：元）")
    private BigDecimal medMoney;
    @ApiModelProperty("调解案件状态：待审核AUDIT,已立案FILING,已过期EXPIRED,已撤案WITHDRAWN,已结案RESOLVED,已拒绝REJECTED,结案审批中RESOLVED_APPLYING,撤案审批中WITHDRAWN_APPLYING")
    private String caseStatus;
    @ApiModelProperty("调解案件状态描述")
    private String caseStatusDesc;
    @ApiModelProperty("调解立案日期")
    @JSONField(format = "yyyy-MM-dd")
    private Date medFilingDate;
    @ApiModelProperty("调解截至日期")
    @JSONField(format = "yyyy-MM-dd")
    private Date medExpiryDate;
    @ApiModelProperty("助理调解截止日")
    @JSONField(format = "yyyy-MM-dd")
    private Date assistCaseExpireDate;
    @ApiModelProperty("调解员")
    private String currentCollectorRealName;
    @ApiModelProperty("助理调解员")
    private String assistCollectorRealName;
    @ApiModelProperty(value = "最近电话码时间(最近电话时间)")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;
}
