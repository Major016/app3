package cn.caijiajia.themis.dto.vo.workOrder;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 工单列表
 *
 * @author shijianpeng
 */
@ApiModel(description = "工单列表")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WorkOrderListVO implements Serializable {
    private static final long serialVersionUID = -8781856402748586916L;
    @ApiModelProperty(value = "渠道")
    private String source;
    @ApiModelProperty(value = "渠道-描述")
    private String sourceDesc;
    @ApiModelProperty(value = "工单类型")
    private String orderType;
    @ApiModelProperty(value = "工单类型-描述")
    private String orderTypeDesc;
    @ApiModelProperty(value = "工单编号")
    private String bpmNo;
    @ApiModelProperty(value = "客户号")
    private String caseNumber;
    @ApiModelProperty(value = "uid")
    private String uid;
    @ApiModelProperty(value = "手机号码")
    private String mobile;
    @ApiModelProperty(value = "是否加急")
    private Integer isUrgent;
    @ApiModelProperty(value = "是否加急-描述")
    private String isUrgentDesc;
    @ApiModelProperty(value = "是否催办")
    private Integer isUrge;
    @ApiModelProperty("工单创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
    @ApiModelProperty(value = "工单状态")
    private String orderStatus;
    @ApiModelProperty(value = "工单状态-描述")
    private String orderStatusDesc;
    @ApiModelProperty(value = "任务摘要")
    private String taskType;
    @ApiModelProperty(value = "任务摘要-描述")
    private String taskTypeDesc;
    @ApiModelProperty(value = "处理人")
    private String handler;
    @ApiModelProperty("处理时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date handleTime;
    @ApiModelProperty(value = "处理结果")
    private String handleResult;
    @ApiModelProperty(value = "审批状态")
    private String auditStatus;
    @ApiModelProperty(value = "审批结果")
    private String auditStatusDesc;
    @ApiModelProperty("是否展示感叹号")
    private boolean isView;
    @ApiModelProperty("是否有工单处理的权限")
    private boolean handleOrder;
    @ApiModelProperty(value = "处理人id")
    private Long operatorId;
}
