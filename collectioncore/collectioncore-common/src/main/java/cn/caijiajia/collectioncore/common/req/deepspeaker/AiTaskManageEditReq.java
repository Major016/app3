package cn.caijiajia.collectioncore.common.req.deepspeaker;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * 文件名：AiRobotManageCreateReq
 * 创建日期：2025/10/27
 * 作者：sukailiang
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiTaskManageCreateReq", description = "任务提交请求")
public class AiTaskManageEditReq {

    @NotBlank(message = "任务编号不能为空")
    @ApiModelProperty("任务编号")
    private String taskNo;

    @NotBlank(message = "任务名称不能为空")
    @ApiModelProperty("任务名称")
    private String taskName;

    @NotBlank(message = "机器人Id不能为空")
    @ApiModelProperty("机器人Id")
    private String aiBotId;

    @NotNull(message = "任务对象不能为空")
    @ApiModelProperty("对象类型：1 用户 2组织")
    private Integer taskObject;

    @ApiModelProperty("组织信息集合")
    private List<Organization> organizationList;

    @ApiModelProperty("坐席信息集合")
    private List<Employee> employeeList;



    @NotNull(message = "有效期开始时间不能为空")
    @ApiModelProperty("有效期开始时间")
    private Date validityStartTime;

    @NotNull(message = "有效期结束时间不能为空")
    @ApiModelProperty("有效期结束时间")
    private Date validityEndTime;

    @ApiModelProperty("节假日禁推标识，默认false")
    private boolean holidayFlag;

    @NotNull(message = "完成规则不能为空")
    @ApiModelProperty("完成规则")
    private FinishRuleInfo finishRuleInfo;

    /**
     * 完成规则
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class FinishRuleInfo {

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
