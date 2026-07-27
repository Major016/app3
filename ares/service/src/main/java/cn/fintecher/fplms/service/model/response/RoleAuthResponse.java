package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 角色权限
 *
 * @author shijianpeng
 */
@Data
public class RoleAuthResponse implements Serializable {
    private static final long serialVersionUID = 4363909418782507614L;
    @ApiModelProperty("资源")
    private List<ResourceResponse> resources;
    @ApiModelProperty("数据权限")
    private String dataAuth;
}
