package cn.caijiajia.aresplus.dto.req.repay;

import cn.caijiajia.collectionbase.model.BaseUserModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * OfflineRepayOrderTrialReq
 *
 * @author shijianpeng
 */
@Data
public class OfflineRepayOrderTrialReq {
    @ApiModelProperty(value = "客户号")
    @NotBlank(message = "客户号不能为空")
    private String caseNumber;
    @ApiModelProperty(value = "订单分期明细")
    @NotEmpty(message = "订单分期明细不能为空")
    private List<PlanInfo> planInfos;

    @ApiModelProperty(value = "当前登录用户信息", hidden = true)
    @NotNull(message = "当前登录用户信息不能为空")
    private BaseUserModel baseUserModel;

    /**
     * 订单分期明细
     **/
    @Data
    public static class PlanInfo {
        @ApiModelProperty(value = "订单号")
        @NotBlank(message = "订单号不能为空")
        private String orderNo;
        @ApiModelProperty(value = "分期号")
        @NotBlank(message = "分期号不能为空")
        private String planNo;
        @ApiModelProperty(value = "还款日期")
        @NotBlank(message = "还款日期不能为空")
        @DateTimeFormat(pattern = "yyyy-MM-dd")
        private Date repayDate;
    }
}
