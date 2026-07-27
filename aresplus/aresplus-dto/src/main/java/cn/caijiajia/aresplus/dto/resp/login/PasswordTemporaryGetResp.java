package cn.caijiajia.aresplus.dto.resp.login;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * PasswordTemporaryGetResp
 *
 * @author shijianpeng
 */
@Data
public class PasswordTemporaryGetResp implements Serializable {
    private static final long serialVersionUID = -7353039626528376061L;
    @ApiModelProperty(value = "次数", required = true)
    private Integer count;
}