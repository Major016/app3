package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.WorkOrderAuditStatus;
import cn.fintecher.fplms.common.enums.WorkOrderType;
import cn.fintecher.fplms.entity.domain.QPlcWorkOrder;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.List;
import java.util.Objects;

@Data
public class QueryWorkOrderListRequest{

    @ApiModelProperty("工单编号")
    private String bpmNo;

    @ApiModelProperty("客户uid")
    private String uid;

    @ApiModelProperty("客户手机号码")
    private String mobile;

    @ApiModelProperty("客户号")
    private String custNo;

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
    private WorkOrderAuditStatus auditResult;

    @ApiModelProperty("是否加急")
    private Integer isUrgent;

    @ApiModelProperty("处理人")
    private String handler;

    @ApiModelProperty("处理人机构")
    private List<Long> deptId;

    @ApiModelProperty("工单类型")
    private WorkOrderType orderType;

    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder builder = new BooleanBuilder();
        QPlcWorkOrder plcWorkOrder = QPlcWorkOrder.plcWorkOrder;

        //工单编号
        if (!StringUtils.isEmpty(bpmNo)) {
            builder.and(plcWorkOrder.bpmNo.eq(bpmNo));
        }
        //客户uid
        if (!StringUtils.isEmpty(uid)) {
            builder.and(plcWorkOrder.uid.eq(uid));
        }
        //客户手机号码
        if (!StringUtils.isEmpty(mobile)) {
            builder.and(plcWorkOrder.mobile.eq(mobile));
        }
        //客户号
        if (!StringUtils.isEmpty(custNo)) {
            builder.and(plcWorkOrder.custNo.eq(custNo));
        }
        //任务摘要
        if (!StringUtils.isEmpty(taskType)) {
            builder.and(plcWorkOrder.taskType.eq(taskType));
        }
        //是否加急
        if (!StringUtils.isEmpty(isUrgent)) {
            builder.and(plcWorkOrder.isUrgent.eq(isUrgent));
        }
        //工单起始时间
        if (!Objects.isNull(orderBeginTime)) {
            builder.and(plcWorkOrder.createdAt.gt(orderBeginTime));
        }
        //工单截止时间
        if (!Objects.isNull(orderEndTime)) {
            builder.and(plcWorkOrder.createdAt.lt(orderEndTime));
        }

        //工单处理时间
        if (!Objects.isNull(handleBeginTime)) {
            builder.and(plcWorkOrder.updatedAt.gt(handleBeginTime));
        }
        //工单处理时间
        if (!Objects.isNull(handleEndTime)) {
            builder.and(plcWorkOrder.updatedAt.lt(handleEndTime));
        }

        //工单状态
        if (!StringUtils.isEmpty(orderStatus)) {
            builder.and(plcWorkOrder.orderStatus.eq(orderStatus));
        }

        //审批状态
        if (Objects.nonNull(auditResult)) {
            builder.and(plcWorkOrder.auditStatus.eq(auditResult));
        }

        //工单状态
        if (Objects.nonNull(orderType)) {
            builder.and(plcWorkOrder.orderType.eq(orderType));
        }

        return builder;
    }
}
