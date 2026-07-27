package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author: qijigui
 * @CreateDate: 2019/2/18 14:53
 * @Description:
 */
@Data
public class FollowupBackCountResponse {

    @ApiModelProperty("组织机构名称")
    private String deptName;

    @ApiModelProperty("催收员")
    private String collectorName;

    @ApiModelProperty("催收员id")
    private Long collectorId;

    @ApiModelProperty("行动码")
    private String followupBack;

    @ApiModelProperty("电话码")
    private String phoneStatus;

    @ApiModelProperty("数量")
    private Integer count;

}
