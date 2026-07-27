package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.entity.managentment.Role;
import cn.fintecher.fplms.entity.managentment.UserField;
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
public class UserResponse {

    @ApiModelProperty("用户Id")
    private Long id;

    @ApiModelProperty("用户Id")
    private Long agentId;

    @ApiModelProperty("用户名—登录名")
    private String userName;

    @ApiModelProperty("姓名-展示")
    private String realName;

    @ApiModelProperty("经办代号")
    private String handCode;

    @ApiModelProperty("用户状态")
    private ProfessionalStatus userStatus;

    @ApiModelProperty(value = "角色名称")
    private String roleName;

    @ApiModelProperty("分案开关")
    private SwitchState caseSwitch;

    @ApiModelProperty("催收员等级ABCD用于分案比例")
    private UserLevel userLevel;

    @ApiModelProperty("用户邮箱")
    private String userEmail;

    @ApiModelProperty("员工工号")
    private String employeeNumber;

    @ApiModelProperty("分案系数")
    private BigDecimal proportion;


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

    @ApiModelProperty(value = "角色ID")
    private List<Long> roleIds;

    @ApiModelProperty("身份证号")
    private String idCard;

    @ApiModelProperty("用工形式")
    private String userForm;

    @ApiModelProperty("入职时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date entryTime;

    @ApiModelProperty("住宅地址")
    private String area;

    @ApiModelProperty("毕业院校")
    private String graduateSchool;

    @ApiModelProperty("毕业专业")
    private String education;

    @ApiModelProperty("紧急联系人姓名")
    private String relationName;

    @ApiModelProperty("紧急联系人关系")
    private String relationShip;

    @ApiModelProperty("紧急联系人手机号")
    private String relationPhone;

    @ApiModelProperty("是否管理员")
    private Integer isAdmin;

    @ApiModelProperty("经办人手机号")
    private String handPhone;


    @ApiModelProperty("操作人Id")
    private Long operatorId;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("人员类型")
    @Column(columnDefinition = "varchar(50) comment '人员类型'")
    private String userType;

    @ApiModelProperty("职场")
    @Column(columnDefinition = "varchar(50) comment '职场'")
    private String jobMarket;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "dept_id")
    @ApiModelProperty(notes = "用户所在部门的id")
    private Department department;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "plc_user_role", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "role_id"))
    @ApiModelProperty(notes = "用户所拥有的角色")
    private Set<Role> roles;

    @ApiModelProperty("模块")
    @Column(columnDefinition = "varchar(50) comment '模块'")
    private String module;

    @ApiModelProperty("部门")
    @Column(columnDefinition = "varchar(50) comment '部门'")
    private String dept;

    private Set<UserField> fieldCodeList;

    @ApiModelProperty("分案情况")
    @Column(columnDefinition = "varchar(50) comment '分案情况'")
    private String caseDiscount;

    @ApiModelProperty("坐席辅助")
    private CallAssistType callAssistType;

    @ApiModelProperty("作业标签")
    private String jobLabel;

    @ApiModelProperty("是否挂网：1-是、0-否")
    private String hangingNetFlag;

    @ApiModelProperty("证件照Id")
    private Long idPhotoId;

    @ApiModelProperty("业务类型:MEDIATION-调解、COLLECTION-催收")
    private String businessType;

    @ApiModelProperty("擅长领域:选项来自于常量expertiseAreas")
    private String expertiseAreas;

    @ApiModelProperty("登录方式")
    private String loginWay;

    @ApiModelProperty("账号状态：WAIT_LOCK-待锁止，LOCKED-锁止，NORMAL-正常")
    private String accountStatus;
}
