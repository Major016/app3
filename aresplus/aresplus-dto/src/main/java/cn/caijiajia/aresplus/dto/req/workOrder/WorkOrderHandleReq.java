package cn.caijiajia.aresplus.dto.req.workOrder;


import cn.caijiajia.aresplus.dto.req.user.CurrentUserReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
 * 工单处理请求
 *
 * @author shijianpeng
 */
@ApiModel(description = "工单处理请求")
@Data
public class WorkOrderHandleReq implements Serializable {
    private static final long serialVersionUID = -1636389956909001129L;
    // 通用参数
    @ApiModelProperty(value = "工单编号", required = true)
    @NotBlank(message = "工单编号必填")
    private String bpmNo;
    @ApiModelProperty(value = "处理类型")
    @NotBlank(message = "处理类型必填")
    private String handleType;
    @ApiModelProperty(value = "处理意见")
    private String handleResult;
    @ApiModelProperty(value = "联系电话")
    private String contactPhone;
    @ApiModelProperty(value = "电话流水id")
    private String callId;
    @ApiModelProperty(value = "上传附件文件Id")
    private String fileIdEn;

    // 投诉安抚-start
    @ApiModelProperty(value = "任务摘要")
    private String taskType;
    @ApiModelProperty("会话类型")
    private String sessionType;
    // 投诉安抚-end

    // 投诉处理-start
    @ApiModelProperty(value = "疑似黑产标记")
    private String darkIndustryMark;
    @ApiModelProperty(value = "处理方式")
    private String dealType;
    @ApiModelProperty(value = "结案类型")
    private String closureType;
    @ApiModelProperty(value = "责任人")
    private String liableStaffId;
    @ApiModelProperty(value = "投诉归属日期:yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date complaintAttributionDate;
    @ApiModelProperty(value = "催收阶段")
    private String collectionStage;
    @ApiModelProperty(value = "机构名称")
    private String deptName;
    // 投诉处理-end

    @ApiModelProperty("当前用户")
    @NotNull(message = "当前用户不为空")
    private CurrentUserReq currentUserReq;

    @ApiModelProperty(value = "9号文")
    private Integer involvesDocument9;
}
