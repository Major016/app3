package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


@Data
public class AddUserRoleRequest{

    @ApiModelProperty("角色Id")
    private Long roleId;

    @ApiModelProperty("用戶Id")
    private List<Long> userIds;

}
