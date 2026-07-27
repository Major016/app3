package cn.fintecher.fplms.service.model;

import cn.fintecher.fplms.common.enums.ApplyStatus;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Description 队列审批后参数实体
 * @Date 2020/11/19 17:46
 **/
@Data
public class ReviewCallModel {

    @ApiModelProperty(notes = "流程申请ID")
    private Long applyId;

    @ApiModelProperty(notes = "队列id")
    private Long queueId;

    @ApiModelProperty(notes = "审批结果")
    private ApplyStatus applyStatus;

    @ApiModelProperty(notes = "审批日期")
    private Date reviewDate;

    @ApiModelProperty(notes = "审批人")
    private String reviewer;

    @ApiModelProperty(notes = "审批意见")
    private String opinion;
}
