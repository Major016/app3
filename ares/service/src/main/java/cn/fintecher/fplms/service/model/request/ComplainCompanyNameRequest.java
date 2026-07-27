package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ComplainCompanyNameRequest {
    @ApiModelProperty("外包公司名字")
    private String companyName;
    @ApiModelProperty("外包公司编号")
    private String companyNo;
}
