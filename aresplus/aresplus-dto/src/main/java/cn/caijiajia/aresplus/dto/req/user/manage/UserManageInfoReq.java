package cn.caijiajia.aresplus.dto.req.user.manage;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 获取用户管理详情
 *
 * @author shijianpeng
 */
@ApiModel(description = "获取用户管理详情")
@Data
public class UserManageInfoReq implements Serializable {
    private static final long serialVersionUID = -5101100120546654032L;
    @ApiModelProperty(value = "用户Id")
    @NotNull(message = "用户Id不为空")
    private Long id;
}
