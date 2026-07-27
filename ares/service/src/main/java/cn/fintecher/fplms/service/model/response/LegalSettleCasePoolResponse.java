package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.enums.FollowupBack;
import cn.fintecher.fplms.common.enums.TurnSource;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Author: chengyuanbo
 * @Description: 法务案件结清案件查询Response
 * @Date 2020/3/9
 */
@Data
public class LegalSettleCasePoolResponse extends CaseInfoResponse {

    @ApiModelProperty(value = "临时催收员")
    private String tempCollectorRealName;

    @ApiModelProperty(value = "永久催收员")
    private String currentCollectorRealName;

    @ApiModelProperty(value = "流转来源")
    @Enumerated(EnumType.STRING)
    private TurnSource turnSource;

    @ApiModelProperty("案件流入时间")
    private Date recordFollowInTime;

    @ApiModelProperty("案件分配时间")
    private Date distributeTime;

    @ApiModelProperty("最新跟进时间")
    private Date followupTime;

    @ApiModelProperty("催收反馈/行动码")
    @Enumerated(EnumType.STRING)
    private FollowupBack followupBack;

    @ApiModelProperty(value = "留案到期日期")
    private Date leaveDueDate;

    @ApiModelProperty(value = "留案标志")
    @Enumerated(EnumType.STRING)
    private CommonFlag leaveCaseFlag;

    @ApiModelProperty(value = "最近还款日")
    private Date latelyPayDate;

    @ApiModelProperty(value = "最近还款金额")
    private BigDecimal latelyPayAmount;

    @ApiModelProperty("系统还款金额")
    private BigDecimal paymentAmount = new BigDecimal(0);

    @ApiModelProperty(value = "结清时间")
    private Date createTime;

}
