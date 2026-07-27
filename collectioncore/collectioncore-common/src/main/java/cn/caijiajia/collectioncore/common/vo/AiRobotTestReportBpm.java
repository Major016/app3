package cn.caijiajia.collectioncore.common.vo;

import cn.caijiajia.collectioncore.common.req.deepspeaker.AiRobotGrayReleaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 机器人测试结果BPM数据
 * 创建日期：2026/03/19
 * 作者：pf
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiRobotTestReportBpm", description = "机器人测试结果BPM数据")
public class AiRobotTestReportBpm {
    @ApiModelProperty(value = "报告key")
    private String REPORTKEY;

    @ApiModelProperty(value = "描述")
    private String REPORTDESC;

    @ApiModelProperty(value = "是否通过")
    private String PASS;
}
