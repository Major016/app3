package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.Date;

@Data
@Component
public class CaseStayQueryLogRequest {

    @ApiModelProperty(value = "账户号")
    private String caseNumber;

    @ApiModelProperty(value = "客户号")
    private Long personalId;

    @ApiModelProperty(value = "客户姓名")
    private String personalName;

    @ApiModelProperty(value = "证件号")
    private String idCard;

    @ApiModelProperty(value = "手机号")
    private String mobileNo;

    @ApiModelProperty(value = "申请人")
    private String applyRealName;

    @ApiModelProperty(value = "申请时间")
    private String applyTime;

    @ApiModelProperty(value = "结束时间")
    private Date applyTimeMax;

    @ApiModelProperty(value = "开始时间")
    private Date applyTimeMin;

    @ApiModelProperty(value = "留案申请原因")
    private String applyDescription;

    @ApiModelProperty(value = "机构号")
    private String departmentCode;

}
