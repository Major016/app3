package cn.caijiajia.themis.dto.req.vcode;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 验证码入参
 */
@Data
@ApiModel(value = "VcodeReq",description = "验证码入参")
public class VcodeReq {
    @ApiModelProperty(value = "手机号")
    @NotNull(message = "手机号不能为空")
    private String mobile;
    @ApiModelProperty(value = "发送验证码时返回的流水号")
    private String seqNo;
    @ApiModelProperty(value = "用户收到的验证码")
    private String vcode;

    @ApiModelProperty(value = "调解中心")
    private String medCenter;
}
