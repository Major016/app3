package cn.caijiajia.aresplus.dto.req.user;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * CurrentUserReq
 *
 * @author shijianpeng
 */
@ApiModel(description = "当前用户请求")
@Data
public class CurrentUserReq implements Serializable {
    private static final long serialVersionUID = 1622398267258147635L;
    // 以下字段，各自应用必须要给
    @NotNull(message = "用户Id必传")
    @ApiModelProperty(value = "用户ID", hidden = true)
    private Long userId;
    @NotBlank(message = "用户名必传")
    @ApiModelProperty(value = "用户名—登录名", hidden = true)
    private String userName;
    @ApiModelProperty(value = "数据权限：当前所属机构下(+机构负责人)-机构及子机构下面所有人", hidden = true)
    private List<Long> deptAllUserId;
    @ApiModelProperty(value = "选择的租户", hidden = true)
    private String selectTenantCode;
    @ApiModelProperty(value = "角色权限类型", hidden = true)
    private String dataAuth;
}
