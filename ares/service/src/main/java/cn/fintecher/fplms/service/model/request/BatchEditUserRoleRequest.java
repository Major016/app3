package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author
 */
@Data
public class BatchEditUserRoleRequest {

    @ApiModelProperty("用户Id")
    private List<Long> userIds;

    @ApiModelProperty("角色Id")
    private Long roleId;

}
