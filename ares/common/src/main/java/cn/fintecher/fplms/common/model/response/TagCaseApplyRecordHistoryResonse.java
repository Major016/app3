package cn.fintecher.fplms.common.model.response;

import cn.fintecher.fplms.common.enums.ApplyStatus;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class TagCaseApplyRecordHistoryResonse {
    @ApiModelProperty(value = "审批人")
    private String approvalName;
    @ApiModelProperty(value = "审批时间")
    private Date approvalTime;
    @ApiModelProperty(value = "审批状态")
    private ApplyStatus applyStatus;
    @ApiModelProperty(value = "审批意见")
    private String approvalOpinion;
}
