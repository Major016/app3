package cn.caijiajia.themis.dto.resp.system;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * SysLoginResp
 *
 * @author shijianpeng
 */
@ApiModel(value = "SysLoginResp", description = "登录响应")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SysLoginResp implements Serializable {
    private static final long serialVersionUID = 523267062693249881L;
    @ApiModelProperty("登录成功返回Token")
    private String token;
    @ApiModelProperty("用户ID")
    private Long userId;
}
