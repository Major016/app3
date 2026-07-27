package cn.fintecher.fplms.service.model.response;


import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.enums.FollowupBack;
import cn.fintecher.fplms.common.enums.TurnSource;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @Author: SunHao
 * @Description: 外访案件结清案件查询Response
 * @Date 2018/9/28
 */

@Data
public class VisitSettleCasePoolResponse extends CaseInfoResponse {

    @ApiModelProperty(value = "永久催收员")
    private String currentCollectorRealName;

    @ApiModelProperty(value = "临时催收员")
    private String tempCollectorRealName;

    @ApiModelProperty(value = "流转来源")
    private TurnSource turnSource;

    @ApiModelProperty("案件流入时间")
    private Date recordFollowInTime;

    @ApiModelProperty("案件分配时间")
    private Date distributeTime;

    @ApiModelProperty("最新跟进时间")
    private Date followupTime;

    @ApiModelProperty(value = "最近还款金额")
    private BigDecimal latelyPayAmount;

    @ApiModelProperty(value = "最近还款日")
    private Date latelyPayDate;

    @ApiModelProperty("催收反馈/行动码")
    private FollowupBack followupBack;

    @ApiModelProperty(value = "留案标志")
    private CommonFlag leaveCaseFlag;

    @ApiModelProperty(value = "留案到期日期")
    private Date leaveDueDate;

}
