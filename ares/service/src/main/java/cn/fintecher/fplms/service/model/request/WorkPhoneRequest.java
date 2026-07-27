package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * The type Work phone request.
 */
@Data
public class WorkPhoneRequest {

    @ApiModelProperty(value = "联系人id")
    private Long id;

    @ApiModelProperty(value = "客户号")
    private String  caseNumber;

    @ApiModelProperty(value = "联系人号码")
    private String contPhone;

    @ApiModelProperty(value = "线路类型")
    private String circuitType;


}
