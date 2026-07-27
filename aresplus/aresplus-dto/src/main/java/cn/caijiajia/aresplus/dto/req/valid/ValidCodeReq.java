package cn.caijiajia.aresplus.dto.req.valid;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 验证验证码请求
 *
 * @author shijianpeng
 */
@ApiModel(description = "验证验证码请求")
@Data
public class ValidCodeReq implements Serializable {
    private static final long serialVersionUID = 2335102648787465667L;
    @ApiModelProperty("验证码Id")
    private String codeId;
    @ApiModelProperty("验证码")
    private String code;
}
