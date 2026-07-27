package cn.caijiajia.aresplus.dto.req.login;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * LoginCheckReq
 *
 * @author shijianpeng
 */
@Data
public class LoginCheckReq implements Serializable {
    private static final long serialVersionUID = -828115498192308107L;
    @ApiModelProperty(value = "用户名", required = true)
    @NotBlank(message = "用户名必填")
    private String userName;
}
