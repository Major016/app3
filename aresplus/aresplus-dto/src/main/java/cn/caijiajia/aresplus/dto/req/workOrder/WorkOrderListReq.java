package cn.caijiajia.aresplus.dto.req.workOrder;

import cn.caijiajia.aresplus.dto.common.PageRequest;
import cn.caijiajia.aresplus.dto.req.user.CurrentUserReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * 工单列表请求
 *
 * @author shijianpeng
 */
@ApiModel(description = "工单列表请求")
@EqualsAndHashCode(callSuper = true)
@Data
public class WorkOrderListReq extends PageRequest {
    private static final long serialVersionUID = -7275300677312426907L;
    @ApiModelProperty("工单编号")
    private String bpmNo;
    @ApiModelProperty("客户uid")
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
    @ApiModelProperty("工单类型")
    private List<String> orderTypes;
    @ApiModelProperty("当前用户")
    @NotNull(message = "当前用户不为空")
    private CurrentUserReq currentUserReq;
    @ApiModelProperty("是否需要明细")
    private Boolean isNeedDetail;
}
