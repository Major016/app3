package cn.caijiajia.collectioncore.common.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description: 质检BPM配置对象
 * @author: Vinson
 * @version: 1.0
 * @create: 2022-02-08 20:23
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QualityProcessKeyVo{

    @ApiModelProperty("流程Key")
    private String processKey;

    @ApiModelProperty("流程名称")
    private String processName;

    @ApiModelProperty("流程标题")
    private String processIssue;

    @ApiModelProperty("流程任务简要说明-移动端显示")
    private String processSummary;

    @ApiModelProperty("流程任务过期时间")
    private Integer processDueDays;

    @ApiModelProperty("接口扩展参数-暂无用")
    private String extParams;
}
