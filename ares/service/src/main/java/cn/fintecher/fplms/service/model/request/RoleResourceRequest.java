package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Set;

/**
 * @Author: qijigui
 * @Date: 2018-09-12 09:17
 * @Description:
 */
@Data
public class RoleResourceRequest {

    @ApiModelProperty("角色Id")
    private Long roleId;
    @ApiModelProperty("资源Id集合")
    private Set<Long> resourceIds;

}
