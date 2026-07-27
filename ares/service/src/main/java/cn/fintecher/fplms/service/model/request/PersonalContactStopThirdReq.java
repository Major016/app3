package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * PersonalContactStopThirdReq
 *
 * @author shijianpeng
 */
@Data
public class PersonalContactStopThirdReq implements Serializable {
    private static final long serialVersionUID = 6749758068996983196L;
    @ApiModelProperty(value = "案件号", required = true)
    @NotBlank
    private String caseNumber;
    @ApiModelProperty(value = "停催类型:停催电话-STOP_PHONE,停催短信-STOP_SMS", required = true)
    @NotEmpty
    private List<String> applyCategories;
    @ApiModelProperty(value = "停催原因", required = true)
    @NotBlank
    private String applyReason;
    @ApiModelProperty(value = "停催天数", required = true)
    @Max(value = 365, message = "停催天数最大值为365")
    @NotNull
    private Integer stopCollectionDays;
    @ApiModelProperty(value = "是否永久停催")
    private Boolean forever;
    @ApiModelProperty(value = "备注", required = true)
    @NotBlank
    private String remark;
}
