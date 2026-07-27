package cn.caijiajia.themis.dto.req.law;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 公司请求
 *
 * @author shijianpeng
 */
@ApiModel(value = "CompanyReq", description = "公司详情请求")
@Data
public class CompanyReq implements Serializable {
    private static final long serialVersionUID = 6691904168944271032L;
    @ApiModelProperty("公司Code")
    @NotBlank(message = "公司Code不能为空")
    private String companyCode;
}
