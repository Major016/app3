package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.ProfessionalStatus;
import cn.fintecher.fplms.common.web.BaseCommonSearchRequest;
import cn.fintecher.fplms.entity.managentment.QUser;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * @Author: jian.li
 * @Description: 查询用户请求
 * @Date 2018/10/25
 */
@Data
public class UserQueryRequestBase extends BaseCommonSearchRequest {

    @ApiModelProperty(value = "角色ID")
    private Long roleId;

    @ApiModelProperty(value = "用户状态")
    private ProfessionalStatus userStatus;

    @ApiModelProperty(value = "机构code")
    private String deptCode;


    @Override
    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QUser qUser = QUser.user;
        if (Objects.nonNull(this.roleId)) {
            booleanBuilder.and(qUser.roles.any().id.eq(this.roleId));
        }
        if (Objects.nonNull(this.userStatus)) {
            booleanBuilder.and(qUser.userStatus.eq(this.userStatus));
        }
        if (StringUtils.isNotBlank(this.deptCode)) {
            booleanBuilder.and(qUser.department.deptCode.contains(this.deptCode));
        }
        return booleanBuilder;
    }
}
