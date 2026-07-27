package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.AllocatedStatus;
import cn.fintecher.fplms.common.enums.FollowupStatus;
import cn.fintecher.fplms.common.enums.PersonalType;
import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.common.enums.ReasonCode;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.math.BigDecimal;
import java.util.Date;

/**
 *  @author: qijigui
 * @Date: 2018-11-21 11:38
 * @Description: 返回的公共信息
 */
@Data
public class CaseInfoResponse {

    @ApiModelProperty(value = "客户号")
    private String caseNumber;
    @ApiModelProperty(value = "uid")
    private String uid;
    @ApiModelProperty(value = "客户姓名")
    private String customerName;
    @ApiModelProperty(value = "规则名称")
    private String ruleName;
    @ApiModelProperty(value = "逾期天数")
    private Integer overdueDays;
    @ApiModelProperty(value = "逾期阶段")
    private String overdueStatus;
    @ApiModelProperty(value = "逾期总金额")
    private BigDecimal totalOverdueAmount;
    @ApiModelProperty(value = "总欠款总额")
    private BigDecimal totalUnpaidAmount;
    @ApiModelProperty(value = "总欠款本金")
    private BigDecimal totalUnpaidPrincipal;
    @ApiModelProperty("外包机构名称")
    private String outsourceName;
    @ApiModelProperty(notes = "分配状态")
    @Enumerated(EnumType.STRING)
    private AllocatedStatus allocatedStatus;

    @ApiModelProperty("最近电话码时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date latelyFollowupTime;

    @ApiModelProperty("最近电话码")
    private String phoneCode;

    @ApiModelProperty("当日跟进状态 YES是 NO否")
    private FollowupStatus followupStatus;

    @ApiModelProperty("出催时间")
    @JSONField(format = "yyyy-MM-dd")
    private Date overDate;

     @ApiModelProperty("API标识，例API/HB/MIX")
     private String apiCustomer;

     @ApiModelProperty("API渠道集，例PPD,TCJR,MEITUAN")
     private String apiChannelList;

     @ApiModelProperty("承诺还款留案案件标识")
     private Boolean ptpRetainedCaseFlag;
}
