package cn.caijiajia.collectioncore.common.req.deepspeaker;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 机器人测试结果提交请求（外呼场景）
 * 创建日期：2026/03/19
 * 作者：pf
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiRobotTestSubmitReq", description = "机器人测试结果提交请求（外呼）")
public class AiRobotTestSubmitReq {
    @ApiModelProperty(value = "任务编号")
    private String taskRecordNo;

    @ApiModelProperty(value = "测试报告")
    private List<AiRobotTestCallReport> testReport;

    @ApiModelProperty(value = "描述")
    private String description;

    @ApiModelProperty(value = "上线申请请求数据")
    private AiRobotGrayReleaseReq grayReleaseReq;

    @ApiModelProperty(value = "类型 save:保存测试报告 submit_gray:提交 或 提交&灰度上线")
    private String type;

    /**
     * 测试报告
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AiRobotTestCallReport{

        @ApiModelProperty(value = "报告key")
        private String key;

        @ApiModelProperty(value = "描述")
        private String desc;

        @ApiModelProperty(value = "是否通过")
        private boolean pass;

    }
}
