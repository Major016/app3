package cn.caijiajia.aresplus.dto.req.login;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * PasswordTemporaryGetReq
 *
 * @author shijianpeng
 */
@Data
public class PasswordTemporaryGetReq implements Serializable {
    private static final long serialVersionUID = -828115498192308107L;
    @ApiModelProperty(value = "用户Id", required = true)
    @NotNull(message = "用户Id必填")
    private Long userId;
}
