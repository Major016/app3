package cn.caijiajia.collectionmeasure.application.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * bpm流程key对象
 */
@Data
public class BpmProcessKeyBo {
    @ApiModelProperty("流程名称")
    private String processName;

    @ApiModelProperty("流程标题")
    private String processIssue;

    @ApiModelProperty("流程任务简要说明-移动端显示")
    private String processSummary;

    @ApiModelProperty("流程任务过期时间")
    private Integer processDueDays;

    @ApiModelProperty("流程key")
    private String processKey;
}
