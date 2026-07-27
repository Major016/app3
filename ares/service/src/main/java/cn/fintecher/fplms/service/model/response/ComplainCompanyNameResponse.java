package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ComplainCompanyNameResponse {
    @ApiModelProperty("外包公司编号")
    private String companyNo;
    @ApiModelProperty("外包公司名字")
    private String companyName;
    /**
     * 分案状态 0:开启（有效）  1：关闭（无效）
     */
    @ApiModelProperty("外包公司分案状态")
    private Integer deptStatus;
}
