package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.ProfessionalStatus;
import cn.fintecher.fplms.entity.managentment.QUser;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.util.CollectionUtils;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Objects;

@Data
public class QueryAllUsersRequest {

    @ApiModelProperty("用户名")
    private List<String> userNames;

    @ApiModelProperty("姓名")
    private List<String> realNames;

    @ApiModelProperty("用户状态")
    private ProfessionalStatus userStatus;

    @ApiModelProperty("角色ID")
    @NotNull(message = "角色不能为空")
    private Long roleId;

    @ApiModelProperty("是否拥有角色 true 拥有 ， false 未拥有")
    private Boolean isHaveRole;


    public BooleanBuilder generateQueryBuilder() {
        QUser user = QUser.user;
        BooleanBuilder booleanBuilder = new BooleanBuilder();

        if (Objects.nonNull(isHaveRole) && isHaveRole) {
            booleanBuilder.and(user.roles.any().id.eq(roleId));
        }else {
            booleanBuilder.and(user.roles.any().id.eq(roleId).not());
        }

        if (!CollectionUtils.isEmpty(userNames)) {
            booleanBuilder.and(user.userName.in(userNames));
        }

        if (!CollectionUtils.isEmpty(realNames)) {
            booleanBuilder.and(user.realName.in(realNames));
        }

        if (Objects.nonNull(userStatus)) {
            booleanBuilder.and(user.userStatus.eq(userStatus));
        }

        return booleanBuilder;
    }

}