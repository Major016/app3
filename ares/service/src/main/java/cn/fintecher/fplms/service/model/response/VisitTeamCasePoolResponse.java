package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.CaseMark;
import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.enums.FollowupBack;
import cn.fintecher.fplms.common.enums.TurnSource;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Author: SunHao
 * @Description:
 * @Date 2018/9/27
 */

@Data
public class VisitTeamCasePoolResponse extends CaseInfoResponse {

    @ApiModelProperty(value = "永久催收员")
    private String currentCollectorRealName;

    @ApiModelProperty(value = "临时催收员")
    private String tempCollectorRealName;

    @ApiModelProperty(value = "锁定催收员")
    private String lockCollectorRealName;

    @ApiModelProperty(value = "流转来源")
    private TurnSource turnSource;

    @ApiModelProperty(value = "案件流入时间")
    private Date followInTime;

    @ApiModelProperty(value = "案件分配时间")
    private Date distributeTime;

    @ApiModelProperty(value = "催收跟进时间")
    private Date followUpTime;

    @ApiModelProperty(value = "行动码")
    private FollowupBack followupBack;

    @ApiModelProperty("留案标识")
    private CommonFlag leaveCaseFlag;

    @ApiModelProperty("留案到期时间")
    private Date leaveDueDate;

    @ApiModelProperty(value = "案件标记")
    private CaseMark caseMark;

    @ApiModelProperty(value = "案件详细地址")
    private String addressDetail;
    @ApiModelProperty(value = "机构")
    private String deptName;

    @ApiModelProperty("剩余催收天数(催收员和团队)")
    private Integer personalCollectionRemainingDays;
}
