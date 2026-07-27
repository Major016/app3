package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @Author: jian.li
 * @Description: 案件备注增加Request
 * @Date 2018/10/18
 */
@Data
public class CaseRemarkAddRequest {

    @ApiModelProperty(value = "客户号")
    @NotNull(message = "{caseNumber.is.required}")
    private String caseNumber;

    @ApiModelProperty(value = "注记内容")
    @NotBlank(message = "{caseRemark.contents.required}")
    private String contents;
}
