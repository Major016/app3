package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.CaseMark;
import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.enums.FollowupBack;
import cn.fintecher.fplms.common.enums.TurnSource;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Author: chengyuanbo
 * @Description: 法务案件管理的团队案件池Response
 * @Date 2020/3/9
 */
@Data
public class LegalTeamCasePoolResponse extends CaseInfoResponse {

    @ApiModelProperty(value = "临时催收员")
    private String tempCollectorRealName;

    @ApiModelProperty(value = "永久催收员")
    private String currentCollectorRealName;

    @ApiModelProperty(value = "流转来源")
    private TurnSource turnSource;

    @ApiModelProperty(value = "案件流入时间")
    private Date recordFollowInTime;

    @ApiModelProperty(value = "案件分配时间")
    private Date distributeTime;

    @ApiModelProperty(value = "最新跟进时间")
    private Date followupTime;

    @ApiModelProperty(value = "催收反馈/行动码")
    private FollowupBack followupBack;

    @ApiModelProperty(value = "锁定催收员真实姓名")
    private String lockCollectorRealName;

    @ApiModelProperty(value = "留案到期日期")
    private Date leaveDueDate;

    @ApiModelProperty(value = "留案标志")
    private CommonFlag leaveCaseFlag;

    @ApiModelProperty(value = "案件标记")
    private CaseMark caseMark;

    @ApiModelProperty(value = "机构")
    private String deptName;

    @ApiModelProperty("剩余催收天数(催收员和团队)")
    private Integer personalCollectionRemainingDays;
}
