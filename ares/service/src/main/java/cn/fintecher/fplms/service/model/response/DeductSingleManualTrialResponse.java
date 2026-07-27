package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.service.model.DeductLoanModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 人工单个用户扣款-扣款试算响应
 *
 * @author shijianpeng
 */
@ApiModel(description = "人工单个用户扣款-扣款试算响应")
@Data
public class DeductSingleManualTrialResponse implements Serializable {
    private static final long serialVersionUID = 3378760628149745442L;
    @ApiModelProperty(value = "订单列表")
    private List<DeductLoanModel> loans;
}
