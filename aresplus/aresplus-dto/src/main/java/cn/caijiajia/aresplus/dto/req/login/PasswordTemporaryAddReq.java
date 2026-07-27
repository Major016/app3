package cn.caijiajia.aresplus.dto.req.login;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * PasswordTemporaryAddReq
 *
 * @author shijianpeng
 */
@Data
public class PasswordTemporaryAddReq implements Serializable {
    private static final long serialVersionUID = -3807705802928954905L;
    @ApiModelProperty(value = "用户Id", required = true)
    @NotNull(message = "用户Id必填")
    private Long userId;
    @ApiModelProperty(value = "用户名称", required = true)
    @NotBlank(message = "用户名称必填")
    private String userName;
}
