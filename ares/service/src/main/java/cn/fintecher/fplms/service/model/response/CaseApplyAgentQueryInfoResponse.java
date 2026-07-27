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
public class CaseApplyAgentQueryInfoResponse {

    @ApiModelProperty(value = "案件编号", hidden = true)
    private String caseNumber;

    @ApiModelProperty(value = "渠道", hidden = true)
    private ChannelType channelType;

    @ApiModelProperty(notes = "代办截止时间")
    private Date leaveDueDate;

    @ApiModelProperty(notes = "代理经办人号")
    private String currentAgentCode;

    @ApiModelProperty(notes = "代理经办人姓名")
    private String currentAgentName;

    @ApiModelProperty(value = "案件类型")
    private ApplyCategory applyCategory;

    @ApiModelProperty("代理经办申请原因")
    private String applyDescription;

    @ApiModelProperty(value = "案件所属客户名")
    private String customerName;

    @ApiModelProperty(value = "经办代号")
    private String handlerCode;

    @ApiModelProperty(value = "经办姓名")
    private String handlerName;

    @ApiModelProperty(value = "申请机构")
    private String departmentName;

    @ApiModelProperty(value = "审批状态")
    private ApplyStatus applyStatus;

    @ApiModelProperty(value = "页面代理人提示信息")
    private String pageTipContent;

}
