package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @Author: SunHao
 * @Date: 2018-09-04 17:46
 * @Description:
 */
@Data
public class ModifyCompanyRequest extends CompanyRequest {

    @ApiModelProperty("公司ID")
    @NotNull(message = "{id.is.required}")
    private Long id;

}
