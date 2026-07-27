package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.FollowupBack;
import cn.fintecher.fplms.common.enums.TurnSource;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Author: SunHao
 * @Description: 外访案件管理的停催案件查询Response
 * @Date 2018/9/28
 */

@Data
public class VisitPauseCasePoolResponse extends CaseInfoResponse {

    @ApiModelProperty(value = "永久催收员")
    private String currentCollectorRealName;

    @ApiModelProperty(value = "流转来源")
    private TurnSource turnSource;

    @ApiModelProperty(value = "停催到期时间")
    private Date pauseDueTime;

    @ApiModelProperty("案件流入时间")
    private Date recordFollowInTime;

    @ApiModelProperty("案件分配时间")
    private Date distributeTime;

    @ApiModelProperty("最新跟进时间")
    private Date followupTime;

    @ApiModelProperty("催收反馈/行动码")
    private FollowupBack followupBack;

    @ApiModelProperty("诉讼阶段")
    private String lawPhase;

    @ApiModelProperty("反欺诈结果")
    private String unCheatResult;

}
