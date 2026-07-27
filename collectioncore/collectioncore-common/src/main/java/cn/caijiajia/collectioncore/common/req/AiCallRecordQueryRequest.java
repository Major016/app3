package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Range;

import java.util.Date;
import java.util.List;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/13 10:19
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiCallRecordQueryRequest", description = "外呼记录查询请求实体")
public class AiCallRecordQueryRequest {

    @ApiModelProperty("外呼流水，全局唯一")
    private String bizserial;

    @ApiModelProperty("渠道商集合")
    private List<String> channelCodes;

    @ApiModelProperty("用户id")
    private String uid;

    @ApiModelProperty("外呼对象")
    private List<String> outbondTargets;

    @ApiModelProperty("被叫号码")
    private String mobile;

    @ApiModelProperty("经营计划任务ID")
    private String taskId;

    @ApiModelProperty("外呼状态")
    private List<String> status;

    @ApiModelProperty("请求开始时间")
    private Date beginTime;

    @ApiModelProperty("请求结束时间")
    private Date endTime;

    @ApiModelProperty("外呼开始时间")
    private Date callBeginTime;

    @ApiModelProperty("外呼结束时间")
    private Date callEndTime;

    @ApiModelProperty("接通结果")
    private List<String> answerStatus;

    @ApiModelProperty("沟通结果")
    private List<String> communicationResult;

    @ApiModelProperty("请求状态")
    private List<String> statusDetail;

    @ApiModelProperty("查询页数")
    private Integer pageNo;

    @Range(min = 1, max = 30)
    @ApiModelProperty("查询数量")
    private Integer pageSize;

    @ApiModelProperty("排序规则")
    private String sortCondition;

    @ApiModelProperty("供应商呼叫流水号")
    private String callSerial;

    @ApiModelProperty("推送方式")
    private String actionMode;

    @ApiModelProperty("模板名称")
    private String templateName;

    @ApiModelProperty("租户")
    private String tenant;

    @ApiModelProperty("通话时长起始值，单位秒")
    private Integer durationStart;

    @ApiModelProperty("通话时长结束值，单位秒")
    private Integer durationEnd;
}
