package cn.caijiajia.themis.dto.req.law;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * CompanyConfigReq
 *
 * @author shijianpeng
 */
@ApiModel(value = "CompanyConfigReq", description = "公司配置请求")
@Data
public class CompanyConfigReq implements Serializable {
    private static final long serialVersionUID = -595201362787569524L;
    @ApiModelProperty("公司Code")
    @NotBlank(message = "公司Code不能为空")
    private String companyCode;
}
