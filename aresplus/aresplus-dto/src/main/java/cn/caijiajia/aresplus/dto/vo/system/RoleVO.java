package cn.caijiajia.aresplus.dto.vo.system;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * RoleVo
 *
 * @author shijianpeng
 */
@ApiModel(description = "角色")
@Data
public class RoleVO implements Serializable {
    private static final long serialVersionUID = -7127753276365079332L;
    @ApiModelProperty(value = "id")
    private Long id;
    @ApiModelProperty(value = "角色名称")
    private String roleName;
}
