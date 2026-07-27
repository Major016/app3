package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.ProfessionalStatus;
import cn.fintecher.fplms.common.enums.SwitchState;
import cn.fintecher.fplms.common.enums.UserLevel;
import cn.fintecher.fplms.common.web.BaseCommonSearchRequest;
import cn.fintecher.fplms.entity.managentment.QUser;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @Author: SunHao
 * @Date: 2018-09-04 17:20
 * @Description:
 */
@Data
public class CreateUserRequestBaseOrderByRule {

    @ApiModelProperty("规则id")
    private Long ruleId;

    @ApiModelProperty("用户名—登录名")
//    @NotBlank(message = "{user.username.is.required}")
    private String userName;

    @ApiModelProperty("姓名-展示")
    private String realName;

    @ApiModelProperty("分案开关")
    @NotNull(message = "{user.caseSwitch.is.required}")
    private SwitchState caseSwitch;

    @ApiModelProperty("用户身份证号")
//    @NotNull(message = "{user.idCard.is.required}")
    private String idCard;

    @ApiModelProperty("用户类型")
    private String userType;

    @ApiModelProperty("职场")
    private String jobMarket;

    @ApiModelProperty("员工工号")
    private String employeeNumber;

    @ApiModelProperty("用户邮箱")
    private String userEmail;

    @ApiModelProperty("分案系数")
    private BigDecimal proportion;

    @ApiModelProperty("用户电话")
//    @NotNull(message = "{user.phone.is.required}")
    private String phone;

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

    @ApiModelProperty("机构Code")
    private String deptCode;

    @ApiModelProperty("是否是管理员")
    private Integer isDel;

    @ApiModelProperty("用户ID集合")
    private List<Long> userIds = new ArrayList<>();


    public BooleanBuilder generateAllQueryBuilder() {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QUser qUser = QUser.user;
        // 在职
        booleanBuilder.and(qUser.userStatus.eq(ProfessionalStatus.ONTHEJOB));
        if (StringUtils.isNotBlank(userName)) {
            booleanBuilder.and(qUser.userName.like(this.userName));
        }
        if (StringUtils.isNotBlank(realName)) {
            booleanBuilder.and(qUser.realName.startsWith(this.realName));
        }
        if (StringUtils.isNotBlank(employeeNumber)) {
            booleanBuilder.and(qUser.employeeNumber.like(this.employeeNumber));
        }
        if (Objects.nonNull(this.roleId)) {
            booleanBuilder.and(qUser.roles.any().id.eq(this.roleId));
        }
        if (Objects.nonNull(this.caseSwitch)) {
            booleanBuilder.and(qUser.caseSwitch.eq(this.caseSwitch));
        }
        if (Objects.nonNull(this.phone)) {
            booleanBuilder.and(qUser.phone.eq(this.phone));
        }
        if(!this.userIds.isEmpty()){
            booleanBuilder.and(qUser.id.in(this.userIds));
        }

        return booleanBuilder;
    }


}
