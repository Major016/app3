package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CommonState;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @Author: qijigui
 * @Date: 2018-09-03 11:23
 * @Description:
 */
@Data
public class CompanyRequest {

    @NotBlank(message = "{company.is.required}")
    @ApiModelProperty("公司名字")
    private String companyName;
    @ApiModelProperty("公司地址")
    private String companyAddress;
    @ApiModelProperty("公司电话")
    private String companyPhone;
    @ApiModelProperty("公司状态")
    @NotNull(message = "{company.status.required}")
    private CommonState companyStatus;

}
