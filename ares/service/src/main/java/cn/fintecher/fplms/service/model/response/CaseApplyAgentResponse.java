package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.enums.ChannelType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.List;

@Data
@Component
public class CaseApplyAgentResponse {

    @ApiModelProperty(value = "案件编号", hidden = true)
    private String caseNumber;

    @ApiModelProperty(value = "代理经办人代号清单")
    private List<String> handlerCodeList;

    @ApiModelProperty(value = "渠道")
    private ChannelType channelType;

    @ApiModelProperty(value = "案件类型")
    private ApplyCategory applyCategory;

    @ApiModelProperty("代理经办人申请原因")
    private String applyDescription;

    @ApiModelProperty(value = "案件归属客户名")
    private String customerName;

    @ApiModelProperty(value = "代理经办人申请人")
    private String operatorRealName;

    @ApiModelProperty(value = "申请机构")
    private String departmentName;

    @ApiModelProperty(value = "经办代号")
    private String agentCode;

    @ApiModelProperty(value = "审批状态")
    private ApplyStatus applyStatus;

}
