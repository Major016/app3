package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.web.BaseCommonSearchRequest;
import cn.fintecher.fplms.entity.managentment.QRole;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Objects;

/**
 * @Author: qijigui
 * @Date: 2018-09-26 09:36
 * @Description: 角色请求参数
 */
@Data
public class RoleRequestBase extends BaseCommonSearchRequest {

    @ApiModelProperty("角色Id")
    private Long roleId;

    @ApiModelProperty("角色名称")
    private String roleName;

    @ApiModelProperty("角色状态")
    private CommonState roleStatus;

    @ApiModelProperty("角色名称集合")
    private List<String> roleNames;

    @Override
    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QRole qRole = QRole.role;
        if (Objects.nonNull(this.roleStatus)) {
            booleanBuilder.and(qRole.roleStatus.eq(this.roleStatus));
        }
        if (StringUtils.isNotBlank(this.roleName)) {
            booleanBuilder.and(qRole.roleName.contains(StringUtils.trim(this.roleName)));
        }
        if (Objects.nonNull(this.roleId)) {
            booleanBuilder.and(qRole.id.eq(this.roleId));
        }
        if(CollectionUtils.isNotEmpty(roleNames)){
            booleanBuilder.and(qRole.roleName.in(roleNames));
        }
        return booleanBuilder;
    }
}
