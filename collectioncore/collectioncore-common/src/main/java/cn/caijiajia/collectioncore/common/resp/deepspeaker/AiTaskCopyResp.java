package cn.caijiajia.collectioncore.common.resp.deepspeaker;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 文件名：AiTaskManageListResp
 * 创建日期：2025/10/26
 * 作者：sukailiang
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiTaskManageListResp", description = "任务复制返回结果")
public class AiTaskCopyResp {

    @ApiModelProperty("租户")
    private String tenant;

    @ApiModelProperty("任务名称")
    private String taskName;

    @ApiModelProperty("功能场景：1陪练，2外呼")
    private Integer scene;

    @ApiModelProperty("对象类型：1 用户 2组织")
    private Integer taskObject;

    @ApiModelProperty("业务类型")
    private String businessType;

    @ApiModelProperty("组织信息集合")
    private List<AiTaskCopyResp.Organization> organizationList;

    @ApiModelProperty("坐席信息集合")
    private List<AiTaskCopyResp.Employee> employeeList;

    @ApiModelProperty("机器人Id")
    private String aiBotId;

    @ApiModelProperty("有效期开始时间")
    private Date validityStartTime;

    @ApiModelProperty("有效期结束时间")
    private Date validityEndTime;

    @ApiModelProperty("节假日禁推标识，默认false")
    private boolean holidayFlag;

    @ApiModelProperty("完成规则")
    private AiTaskCopyResp.FinishRuleInfo finishRuleInfo;

    @ApiModelProperty("运行中批次结束时间")
    private String runningBatchEndTime;

    /**
     * 完成规则
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class FinishRuleInfo {

        @ApiModelProperty("频次：1.日 2.周")
        private Integer frequency;

        @ApiModelProperty("开始时间（频次为日时有值,格式为时分秒）")
        private String startTime;

        @ApiModelProperty("结束时间（频次为日时有值,格式为时分秒）")
        private String endTime;

        @ApiModelProperty("完成次数")
        private Integer finishTimes;

        @ApiModelProperty("总分")
        private Integer totalScore;
    }

    /**
     * 坐席信息
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Employee {

        @ApiModelProperty("坐席id")
        private String userId;

        @ApiModelProperty("坐席名称")
        private String userName;
    }

    /**
     * 组织信息
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Organization {

        @ApiModelProperty("组织id")
        private String orgId;

        @ApiModelProperty("组织名称")
        private String orgName;
    }

}