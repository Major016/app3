package cn.fintecher.fplms.common.model.response;

import cn.fintecher.fplms.common.model.UserModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * LoginResp
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class LoginResp extends UserModel {
    private static final long serialVersionUID = -4858796492335978054L;
    @ApiModelProperty("账号状态：WAIT_LOCK-待锁止，LOCKED-锁止，UNLOCK-解锁")
    private String accountStatus;
    @ApiModelProperty("考试Token(仅有待考任务时返回)")
    private String examToken;
    @ApiModelProperty("考试名称(仅有待考任务时返回)")
    private String examName;
}
