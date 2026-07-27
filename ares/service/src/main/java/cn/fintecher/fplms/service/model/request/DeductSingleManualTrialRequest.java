package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.service.model.DeductLoanModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * 人工单个用户扣款-扣款试算请求
 *
 * @author shijianpeng
 */
@ApiModel(description = "人工单个用户扣款-扣款试算请求")
@Data
public class DeductSingleManualTrialRequest {
    @ApiModelProperty("客户Uid")
    @NotBlank(message = "uid不能为空")
    private String uid;
    @ApiModelProperty("订单列表")
    private List<DeductLoanModel> loans;
}