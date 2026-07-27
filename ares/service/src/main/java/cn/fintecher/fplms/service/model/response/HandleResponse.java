package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.ProfessionalStatus;
import cn.fintecher.fplms.common.enums.SwitchState;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Author: chenyuhu
 * @Date: 2021/8/03 18:00
 * @Description:
 */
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

    @ApiModelProperty(value = "机构名称")
    private String deptName;

    @ApiModelProperty("是否管理员")
    private Integer isAdmin;

    @ApiModelProperty("分案开关")
    @Enumerated(EnumType.STRING)
    private SwitchState caseSwitch;

    @ApiModelProperty("用户状态")
    @Enumerated(EnumType.STRING)
    private ProfessionalStatus userStatus;

    @ApiModelProperty("分案系数")
    private BigDecimal proportion;



}
