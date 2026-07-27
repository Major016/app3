package cn.caijiajia.themis.dto.req.workOrder;

import cn.caijiajia.themis.dto.req.PageReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 工单列表请求
 *
 * @author shijianpeng
 */
@ApiModel(description = "工单列表请求")
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WorkOrderListReq extends PageReq {
    private static final long serialVersionUID = -7172061709492206189L;
    @ApiModelProperty(value = "工单编号")
    private String bpmNo;
    @ApiModelProperty("uid")
    private String uid;
    @ApiModelProperty("客户手机号码")
    private String mobile;
    @ApiModelProperty("客户号")
    private String caseNumber;
    @ApiModelProperty("工单状态")
    private Integer orderStatus;
    @ApiModelProperty("工单创建起始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date orderBeginTime;
    @ApiModelProperty("工单创建截止时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date orderEndTime;
    @ApiModelProperty("任务摘要")
    private String taskType;
    @ApiModelProperty("处理起始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date handleBeginTime;
    @ApiModelProperty("处理截止时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date handleEndTime;
    @ApiModelProperty(value = "审批状态")
    private String auditStatus;
    @ApiModelProperty("是否加急")
    private Integer isUrgent;
    @ApiModelProperty("处理人")
    private String handler;
    @ApiModelProperty("工单类型")
    private String orderType;
}
