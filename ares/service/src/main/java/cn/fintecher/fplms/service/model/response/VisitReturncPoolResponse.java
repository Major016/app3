package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.enums.FollowupBack;
import cn.fintecher.fplms.common.enums.TurnSource;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Author: SunHao
 * @Description: 外访归C案件查询Response
 * @Date 2018/9/28
 */
@Data
public class VisitReturncPoolResponse extends CaseInfoResponse {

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

    @ApiModelProperty("跟进时间")
    private Date followupTime;

    @ApiModelProperty("催收反馈/行动码")
    private FollowupBack followupBack;

    @ApiModelProperty(value = "留案到期日期")
    private Date leaveDueDate;

    @ApiModelProperty(value = "留案标志")
    private CommonFlag leaveCaseFlag;
}
