package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.enums.ChannelType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.Date;

@Data
@Component
public class CasePauseActiveResponse {

    @ApiModelProperty(value = "案件编号", hidden = true)
    private String caseNumber;

    @ApiModelProperty(value = "渠道", hidden = true)
    private ChannelType channelType;

    @ApiModelProperty(value = "案件类型")
    private ApplyCategory applyCategory;

    @ApiModelProperty("停催原因")
    private String applyDescription;

    @ApiModelProperty(value = "案件归属客户名")
    private String customerName;

    @ApiModelProperty(value = "停催申请人")
    private String operatorRealName;

    @ApiModelProperty(value = "申请机构")
    private String departmentName;

    @ApiModelProperty(value = "经办代号")
    private String agentCode;

    @ApiModelProperty(value = "停催截止日期")
    private Date leaveDueDate;

    @ApiModelProperty(value = "审批状态")
    private ApplyStatus applyStatus;

    @ApiModelProperty(value = "案件是否停催")
    private boolean isPauseOrActive;

    @ApiModelProperty(value = "页面停催提示信息")
    private String pageTipContent;

}
