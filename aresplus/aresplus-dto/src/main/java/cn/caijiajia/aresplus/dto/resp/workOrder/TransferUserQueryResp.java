package cn.caijiajia.aresplus.dto.resp.workOrder;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**TransferUserQueryResp
 * @author shijianpeng
 */
@Data
public class TransferUserQueryResp implements Serializable {
    private static final long serialVersionUID = 5941564301025295068L;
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
    private String userStatus;
    @ApiModelProperty("分案开关")
    private String caseSwitch;
}