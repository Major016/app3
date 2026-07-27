package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 人工单个用户扣款-前置数据查询请求
 *
 * @author shijianpeng
 */
@ApiModel(description = "人工单个用户扣款-前置数据查询请求")
@Data
public class DeductSingleManualFrontDataRequest implements Serializable {
    private static final long serialVersionUID = 5200410258463639280L;
    @ApiModelProperty(value = "客户Uid（客户Uid、客户号至少有一个）")
    private String uid;
    @ApiModelProperty(value = "客户号（客户Uid、客户号至少有一个）")
    private String caseNumber;
    @ApiModelProperty(value = "扣款类型:OVERDUE_DEDUCT-逾期扣款,PAID_OFF_DEDUCT-结清扣款")
    private String deductType;
}