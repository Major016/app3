package cn.caijiajia.aresplus.dto.req.caseinfo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * CaseInfoReq
 *
 * @author shijianpeng
 */
@Data
public class CaseInfoReq implements Serializable {
    private static final long serialVersionUID = -86387451548726886L;
    @NotBlank(message = "客户号不能为空")
    @ApiModelProperty("客户号")
    private String caseNumber;
}
