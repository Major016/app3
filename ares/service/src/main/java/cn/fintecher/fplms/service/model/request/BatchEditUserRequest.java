package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.SwitchState;
import cn.fintecher.fplms.common.enums.UserLevel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author
 */
@Data
public class BatchEditUserRequest {

    @ApiModelProperty("用户Id")
    private List<Long> userIds;

    @ApiModelProperty("角色Id")
    private List<Long> roleIds;

    @ApiModelProperty("用户Id")
    private Long userId;

    @ApiModelProperty("分案开关")
    private SwitchState caseSwitch;

    @ApiModelProperty("催收员等级")
    private UserLevel userLevel;

    @ApiModelProperty("批量调整类型，ADD:追加;COVER:覆盖")
    private String operationType;
}
