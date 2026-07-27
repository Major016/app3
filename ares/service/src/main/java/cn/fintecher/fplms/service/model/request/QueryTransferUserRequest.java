package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.entity.managentment.QUser;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.util.StringUtils;

import java.util.Objects;

@Data
public class QueryTransferUserRequest {


    @ApiModelProperty("用户名")
    private String userName;

    @ApiModelProperty("姓名")
    private String name;

    @ApiModelProperty("角色名称")
    private String roleName;

    @ApiModelProperty("工号")
    private String employeeNumber;

    @ApiModelProperty("人员类型")
    private String userType;

    @ApiModelProperty("组织结构")
    private Long deptId;

    @ApiModelProperty("工单类型")
    private String workOrderType;

    @ApiModelProperty("角色名称")
    private Long roleId;

    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder builder = new BooleanBuilder();
        QUser user = QUser.user;
        // 用户名
        if (!StringUtils.isEmpty(userName)) {
            builder.and(user.userName.like("%" + userName + "%"));
        }
        // 姓名
        if (!StringUtils.isEmpty(name)) {
            builder.and(user.realName.like("%" + name + "%"));
        }
        // roleName
        if (!StringUtils.isEmpty(roleName)) {
            //roleName
            builder.and(user.roles.any().roleName.eq(roleName));
        }
        // 工号
        if (!StringUtils.isEmpty(employeeNumber)) {
            builder.and(user.employeeNumber.like("%" + employeeNumber + "%"));
        }
        // 人员类型
        if (!StringUtils.isEmpty(userType)) {
            builder.and(user.userType.eq(userType));
        }
        // 组织结构
        if (!Objects.isNull(deptId)) {
            builder.and(user.department.id.eq(deptId));
        }

        return builder;
    }


}
