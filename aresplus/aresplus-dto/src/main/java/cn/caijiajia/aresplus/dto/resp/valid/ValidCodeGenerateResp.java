package cn.caijiajia.aresplus.dto.resp.valid;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author shijianpeng
 */
@ApiModel(description = "生成验证码响应")
@Data
public class ValidCodeGenerateResp implements Serializable {
    private static final long serialVersionUID = 3735197609690291723L;
    @ApiModelProperty("验证码Id")
    private String codeId;
    @ApiModelProperty("验收码图片Base64")
    private String imgBase64;
}
