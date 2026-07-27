package cn.caijiajia.themis.dto.resp.vcode;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 验证码出参
 */
@Data
@ApiModel(value = "VcodeResp",description = "验证码出参")
@NoArgsConstructor
@AllArgsConstructor
public class VcodeResp {
    @ApiModelProperty(value = "发送验证码时返回的流水号")
    private String seqNo;
}
