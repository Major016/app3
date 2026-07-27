package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.common.enums.ProfessionalStatus;
import cn.fintecher.fplms.common.enums.SwitchState;
import cn.fintecher.fplms.common.enums.UserLevel;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.entity.managentment.Role;
import cn.fintecher.fplms.entity.managentment.UserScheduling;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * @Author: qijigui
 * @Date: 2018-09-28 11:38
 * @Description:
 */
@Data
public class UserSchedulingResponse {

    @ApiModelProperty("用户Id")
    private Long id;

    @ApiModelProperty("用户Id")
    private Long agentId;

    @ApiModelProperty("用户名—登录名")
    private String userName;

    @ApiModelProperty("姓名-展示")
    private String realName;

    @ApiModelProperty("用户状态")
    private ProfessionalStatus userStatus;


    @ApiModelProperty("分案开关")
    private SwitchState caseSwitch;


    @ApiModelProperty("分案系数")
    private BigDecimal proportion;

    @ApiModelProperty("排班天数")
    private String schedulingDays;

    @ApiModelProperty("排休天数")
    private String restDays;

    @ApiModelProperty("机构名称")
    private String deptName;

    @ApiModelProperty(value = "部门ID")
    private Long deptId;

    @ApiModelProperty(value = "部门code")
    private String deptCode;

    @ApiModelProperty("机构类型")
    private DepartmentType deptType;

    @ApiModelProperty("操作人")
    private String operatorRealName;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @ApiModelProperty("修改时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("操作人Id")
    private Long operatorId;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "dept_id")
    @ApiModelProperty(notes = "用户所在部门的id")
    private Department department;

    @ApiModelProperty("排班")
    @JoinColumn(name = "userId")
    private Set<UserSchedulingEntity> userSchedulingSet;

}
