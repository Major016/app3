package cn.caijiajia.themis.dto.req.system;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * SysUserModifyReq
 *
 * @author shijianpeng
 */
@ApiModel(value = "SysUserModifyReq", description = "更改当前用户密码请求")
@Data
public class SysUserModifyReq implements Serializable {
    private static final long serialVersionUID = -5463669037603491690L;
    /**
     * oldPassword
     */
    @ApiModelProperty(value = "旧密码", required = true)
    @NotBlank(message = "旧密码必填")
    private String oldPassword;
    /**
     * newPassword
     */
    @ApiModelProperty(value = "新密码", required = true)
    @NotBlank(message = "新密码必填")
    private String newPassword;
}
