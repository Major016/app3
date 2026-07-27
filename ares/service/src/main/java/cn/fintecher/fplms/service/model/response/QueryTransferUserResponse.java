package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.ProfessionalStatus;
import cn.fintecher.fplms.common.enums.SwitchState;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class QueryTransferUserResponse {

    @ApiModelProperty("用户名—登录名")
    private String userName;

    @ApiModelProperty("姓名-展示")
    private String realName;

    @ApiModelProperty(value = "角色名称")
    private String roleName;

    @ApiModelProperty("员工工号")
    private String employeeNumber;

    @ApiModelProperty("人员类型")
    private String userType;

    @ApiModelProperty("机构名称")
    private String deptName;

    @ApiModelProperty("分案系数")
    private BigDecimal proportion;

    @ApiModelProperty("用户状态")
    private ProfessionalStatus userStatus;

    @ApiModelProperty("分案开关")
    private SwitchState caseSwitch;


}
