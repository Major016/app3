package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.FollowupBack;
import cn.fintecher.fplms.common.enums.TurnSource;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author
 */
@Data
public class RobCaseResponse extends CaseInfoResponse {

    @ApiModelProperty(value = "永久催收员")
    private String currentCollectorRealName;

    @ApiModelProperty(value = "流转来源")
    private TurnSource turnSource;

    @ApiModelProperty(value = "案件流入时间")
    private Date followInTime;

    @ApiModelProperty(value = "催收反馈/行动码")
    private FollowupBack followupBack;

    @ApiModelProperty("诉讼阶段")
    private String lawPhase;

    @ApiModelProperty("反欺诈结果")
    private Integer checkResult;

    @ApiModelProperty("机构Id")
    private Long deptId;

    @ApiModelProperty("机构名称")
    private String departmentName;
}
