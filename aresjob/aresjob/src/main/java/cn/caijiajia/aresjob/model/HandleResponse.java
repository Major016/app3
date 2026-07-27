package cn.caijiajia.aresjob.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class HandleResponse {

    private Long id;

    @ApiModelProperty("规则码Id")
    private Long ruleId;

    @ApiModelProperty("经办ID")
    private Long userId;

    @ApiModelProperty("姓名-展示")
    private String realName;

    @ApiModelProperty("员工工号")
    private String employeeNumber;


    @ApiModelProperty("是否管理员")
    private Integer isAdmin;

    @ApiModelProperty("分案开关")
    private String caseSwitch;

    @ApiModelProperty("用户状态")
    private String userStatus;

    @ApiModelProperty("分案系数")
    private BigDecimal proportion;



}
