package cn.caijiajia.aresplus.dto.resp.login;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author shijianpeng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SysLoginValidResp implements Serializable {
    private static final long serialVersionUID = 1057130049556655501L;
    @ApiModelProperty(value = "是否需要验证码")
    private Boolean isNeedValidCode;
}
