package cn.caijiajia.aresplus.dto.req.caseinfo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * BlackCaseCheckReq
 *
 * @author shijianpeng
 */
@Data
public class BlackCaseCheckReq {
    @ApiModelProperty(value = "客户号", required = true)
    @NotBlank(message = "客户号不能为空")
    private String caseNumber;
}
