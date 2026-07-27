package cn.caijiajia.aresplus.dto.req.caseinfo;

import cn.caijiajia.collectionbase.model.BaseUserModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * BlackCaseAddReq
 *
 * @author shijianpeng
 */
@Data
public class BlackCaseAddReq {
    @ApiModelProperty(value = "客户号", required = true)
    @NotBlank(message = "客户号不能为空")
    private String caseNumber;
    @ApiModelProperty(value = "原因", required = true)
    @NotBlank(message = "原因不能为空")
    private String reason;
    @ApiModelProperty(value = "时间戳", required = true)
    @NotBlank(message = "时间戳不能为空")
    private String ts;
    @ApiModelProperty(value = "签名:MD5(客户号+时间戳+盐)", required = true)
    @NotBlank(message = "签名不能为空")
    private String sign;
    @ApiModelProperty(value = "用户信息", hidden = true)
    @NotNull(message = "用户信息不能为空")
    private BaseUserModel baseUserModel;
}
