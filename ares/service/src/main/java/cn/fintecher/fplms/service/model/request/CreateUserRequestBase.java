package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.web.BaseCommonSearchRequest;
import cn.fintecher.fplms.entity.managentment.QUser;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.util.*;

/**
 * @Author: SunHao
 * @Date: 2018-09-04 17:20
 * @Description:
 */
@Data
public class CreateUserRequestBase extends BaseCommonSearchRequest {

    @ApiModelProperty("用户名—登录名")
    private String userName;

    @ApiModelProperty("用户名—登录名")
    private List<String> userNameList;

    @ApiModelProperty("姓名-展示")
    private String realName;

    @ApiModelProperty("姓名-展示")
    private List<String> realNameList;

    @ApiModelProperty("分案开关")
    private SwitchState caseSwitch;

    @ApiModelProperty("用户身份证号")
    private String idCard;

    @ApiModelProperty("用户类型")
    private String userType;

    @ApiModelProperty("用户类型")
    private List<String> userTypes;

    @ApiModelProperty("工作城市")
    private String jobMarket;

    @ApiModelProperty("员工工号")
    private String employeeNumber;

    @ApiModelProperty("员工工号")
    private List<String> employeeNumberList;

    @ApiModelProperty("用户邮箱")
    private String userEmail;

    @ApiModelProperty("分案系数")
    private BigDecimal proportion;

    @ApiModelProperty("机构名称")
    private String orgName;

    @ApiModelProperty("用工形式")
    private String userForm;

    @ApiModelProperty("入职时间")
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

    @ApiModelProperty("是否是管理员")
    private Integer isAdmin;

    @ApiModelProperty("经办人代号")
    private String handCode;

    @ApiModelProperty("经办人手机号")
    private String handPhone;

    @ApiModelProperty("用户状态")
    private ProfessionalStatus userStatus;

    @ApiModelProperty("催收员等级ABCD用于分案比例")
    private UserLevel userLevel;

    @ApiModelProperty("机构Id")
    private Long deptId;

    @ApiModelProperty(value = "角色ID")
    private Long roleId;

    @ApiModelProperty(value = "角色ID")
    private List<Long> roleIds;

    @ApiModelProperty("机构Code")
    private String deptCode;

    @ApiModelProperty("是否是管理员")
    private Integer isDel;

    @ApiModelProperty("用户ID集合")
    private List<Long> userIds = new ArrayList<>();

    @ApiModelProperty("模块")
    private String module;

    @ApiModelProperty("模块")
    private List<String> modules;

    @ApiModelProperty("部门")
    private String dept;

    @ApiModelProperty("动态配置属性字段")
    private List<UserProfileFieldRequest> fieldCodeList;

    @ApiModelProperty("分案情况")
    private String caseDiscount;

    @ApiModelProperty("部门类型,TEL-电催，OUTER-委外")
    private String deptType;

    @ApiModelProperty("文本")
    private String text;


    @ApiModelProperty("坐席辅助")
    private CallAssistType callAssistType;

    @ApiModelProperty("坐席辅助列表")
    private List<String> callAssistTypeList;

    @ApiModelProperty("是否校验租户")
    private Boolean checkTenantCode;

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
    @NotBlank(message = "登录方式不为空")
    private String loginWay;

    @Override
    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QUser qUser = QUser.user;
        if (StringUtils.isNotBlank(userName)) {
            booleanBuilder.and(qUser.userName.like(this.userName));
        }
        if (StringUtils.isNotBlank(realName)) {
            booleanBuilder.and(qUser.realName.startsWith(this.realName));
        }
        if (StringUtils.isNotBlank(employeeNumber)) {
            booleanBuilder.and(qUser.employeeNumber.like(this.employeeNumber));
        }
        if (StringUtils.isNotBlank(deptCode)) {
            booleanBuilder.and(qUser.department.deptCode.startsWith(deptCode));
        }
        if (Objects.nonNull(userStatus)) {
            booleanBuilder.and(qUser.userStatus.eq(userStatus));
        }
        if (Objects.nonNull(this.roleId)) {
            booleanBuilder.and(qUser.roles.any().id.eq(this.roleId));
        }
        if (Objects.nonNull(this.caseSwitch)) {
            booleanBuilder.and(qUser.caseSwitch.eq(this.caseSwitch));
        }
        if (!this.userIds.isEmpty()) {
            booleanBuilder.and(qUser.id.in(this.userIds));
        }
        if (Objects.nonNull(entryTime)) {
            Calendar c = Calendar.getInstance();
            c.setTime(entryTime);
            c.add(Calendar.DAY_OF_MONTH, 1);
            Date endEntryTime = c.getTime();
            booleanBuilder.and(qUser.entryTime.between(entryTime, endEntryTime));
        }
        if (StringUtils.isNotBlank(userType)) {
            booleanBuilder.and(qUser.userType.eq(userType));
        }
        if (!CollectionUtils.isEmpty(this.callAssistTypeList)) {
            List<CallAssistType> assistEnum = new ArrayList<>();
            this.callAssistTypeList.stream().forEach(s->{
                assistEnum.add(CallAssistType.valueOf(s));
            });
            booleanBuilder.and(qUser.callAssistType.in(assistEnum));
        }
        return booleanBuilder;
    }

    public BooleanBuilder generateAllQueryBuilder() {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QUser qUser = QUser.user;
        if (StringUtils.isNotBlank(userName)) {
            booleanBuilder.and(qUser.userName.like(this.userName));
        }
        if (!CollectionUtils.isEmpty(this.userNameList)) {
            booleanBuilder.and(qUser.userName.in(this.userNameList));
        }
        if (StringUtils.isNotBlank(realName)) {
            booleanBuilder.and(qUser.realName.startsWith(this.realName));
        }
        if (!CollectionUtils.isEmpty(this.realNameList)) {
            booleanBuilder.and(qUser.realName.in(this.realNameList));
        }

        if (!CollectionUtils.isEmpty(this.employeeNumberList)) {
            booleanBuilder.and(qUser.employeeNumber.in(this.employeeNumberList));
        }
        if (StringUtils.isNotBlank(employeeNumber)) {
            booleanBuilder.and(qUser.employeeNumber.like(this.employeeNumber));
        }

        if (Objects.nonNull(userStatus)) {
            booleanBuilder.and(qUser.userStatus.eq(userStatus));
        }
        // 角色Id
        if (Objects.nonNull(this.roleId)) {
            booleanBuilder.and(qUser.roles.any().id.eq(this.roleId));
        }
        if (!CollectionUtils.isEmpty(this.roleIds)) {
            booleanBuilder.and(qUser.roles.any().id.in(this.roleIds));
        }
        if (Objects.nonNull(this.caseSwitch)) {
            booleanBuilder.and(qUser.caseSwitch.eq(this.caseSwitch));
        }
        if (!this.userIds.isEmpty()) {
            booleanBuilder.and(qUser.id.in(this.userIds));
        }
        if (Objects.nonNull(entryTime)) {
            Calendar c = Calendar.getInstance();
            c.setTime(entryTime);
            c.add(Calendar.DAY_OF_MONTH, 1);
            Date endEntryTime = c.getTime();
            booleanBuilder.and(qUser.entryTime.between(entryTime, endEntryTime));
        }
        // 人员类型
        if (StringUtils.isNotBlank(userType)) {
            booleanBuilder.and(qUser.userType.eq(userType));
        }
        if (!CollectionUtils.isEmpty(userTypes)) {
            booleanBuilder.and(qUser.userType.in(userTypes));
        }
        if (Objects.nonNull(this.deptType)) {
            if (DepartmentType.TEL.toString().equals(this.deptType)) {
                booleanBuilder.and(qUser.department.deptType.ne(DepartmentType.OUTER));
            } else if (DepartmentType.OUTER.toString().equals(this.deptType)) {
                booleanBuilder.and(qUser.department.deptType.ne(DepartmentType.TEL));
            }
        }
        if (!CollectionUtils.isEmpty(this.callAssistTypeList)) {
            List<CallAssistType> assistEnum = new ArrayList<>();
            this.callAssistTypeList.stream().forEach(s->{
                assistEnum.add(CallAssistType.valueOf(s));
            });
            booleanBuilder.and(qUser.callAssistType.in(assistEnum));
        }
        // 登录方式
        if (StringUtils.isNotBlank(loginWay)) {
            booleanBuilder.and(qUser.loginWay.eq(loginWay));
        }
        return booleanBuilder;
    }
}
