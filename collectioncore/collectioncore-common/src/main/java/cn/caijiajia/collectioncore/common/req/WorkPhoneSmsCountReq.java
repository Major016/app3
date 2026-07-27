package cn.caijiajia.collectioncore.common.req;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * WorkPhoneSmsCountReq
 *
 * @author shijianpeng
 */
@Data
public class WorkPhoneSmsCountReq {
    @ApiModelProperty("sim卡号")
    @NotBlank(message = "sim卡号不能为空")
    private String devicePhone;
    @ApiModelProperty("账号")
    private String userName;
}