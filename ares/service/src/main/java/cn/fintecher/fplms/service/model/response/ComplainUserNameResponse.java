package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.ProfessionalStatus;
import cn.fintecher.fplms.common.enums.SwitchState;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;

/**
 * 被投诉人员列表
 */
@Data
public class ComplainUserNameResponse {
    @ApiModelProperty("经办代号")
    private String handCode;

    @ApiModelProperty("姓名")
    private String userName;

    @ApiModelProperty("所属机构")
    private String deptName;

    @ApiModelProperty("分案开关")
    @Enumerated(EnumType.STRING)
    private SwitchState caseSwitch;

    @ApiModelProperty("是否管理员")
    private Integer isAdmin;

    @ApiModelProperty("状态")
    @Enumerated(EnumType.STRING)
    private ProfessionalStatus state;
}
