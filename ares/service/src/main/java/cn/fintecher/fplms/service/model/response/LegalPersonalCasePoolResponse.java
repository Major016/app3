package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.CaseMark;
import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.enums.FollowupBack;
import cn.fintecher.fplms.common.enums.TurnSource;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Author: jian.li
 * @Description: 个人案件池返回Response
 * @Date 2018/9/26
 */
@Data
public class LegalPersonalCasePoolResponse extends CaseInfoResponse {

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

    @ApiModelProperty(value = "案件标记")
    private CaseMark caseMark;

    @ApiModelProperty(value = "留案标识")
    private CommonFlag leaveCaseFlag;

    @ApiModelProperty(value = "留案到期时间")
    private Date leaveDueDate;

    @ApiModelProperty("剩余催收天数(催收员和团队)")
    private Integer personalCollectionRemainingDays;

}
