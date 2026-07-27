package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;


@Data
@Component
@AllArgsConstructor
@NoArgsConstructor
public class CaseStayQueryLogResponse {

    @ApiModelProperty(value = "分案表ID")
    private Long id;

    @ApiModelProperty(value = "账户号")
    private String caseNumber;

    @ApiModelProperty(value = "客户号")
    private Long personalId;

    @ApiModelProperty(value = "客户姓名")
    private String personalName;

    @ApiModelProperty(value = "手机号")
    private String mobileNo;

    @ApiModelProperty(value = "证件号")
    private String idCard;

    @ApiModelProperty(value = "留案申请原因")
    private String applyDescription;

    @ApiModelProperty(value = "申请人")
    private String applyRealName;

    @ApiModelProperty(value = "申请时间")
    private String applyTime;

    @ApiModelProperty(value = "机构号")
    private String departmentCode;

}
