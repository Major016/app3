package cn.caijiajia.aresplus.dto.req.caseinfo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * PersonalContactMatchReq
 *
 * @author shijianpeng
 */
@Data
public class PersonalContactMatchReq {
    @ApiModelProperty("客户uid")
    private String uid;
    @ApiModelProperty("客户号")
    private String caseNumber;
    @ApiModelProperty("号码")
    @NotBlank(message = "号码不能为空")
    private String phone;
    @ApiModelProperty("租户")
    private String tenantCode;
}
