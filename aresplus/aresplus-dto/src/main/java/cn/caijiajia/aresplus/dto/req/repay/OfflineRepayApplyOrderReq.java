package cn.caijiajia.aresplus.dto.req.repay;

import cn.caijiajia.collectionbase.model.BaseUserModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * OfflineRepayApplyOrderReq
 *
 * @author shijianpeng
 */
@Data
public class OfflineRepayApplyOrderReq {
    @ApiModelProperty(value = "客户号")
    @NotBlank(message = "客户号不能为空")
    private String caseNumber;
    @ApiModelProperty(value = "是否部分还款：Y-是，N-否")
    @NotBlank(message = "是否部分还款不能为空")
    private String partRepayFlag;

    // 订单类
    @ApiModelProperty("应还金额：单位元")
    @NotNull(message = "应还金额不能为空")
    private BigDecimal leftAmount;
    @ApiModelProperty("还款金额：单位元")
    @NotNull(message = "还款金额不能为空")
    private BigDecimal repayAmount;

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
        @ApiModelProperty(value = "期数")
        @NotBlank(message = "期数不能为空")
        private Integer stageNo;
        @ApiModelProperty(value = "还款日期")
        @NotBlank(message = "还款日期不能为空")
        @DateTimeFormat(pattern = "yyyy-MM-dd")
        private Date repayDate;
        @ApiModelProperty("应还金额：单位元")
        @NotNull(message = "应还金额不能为空")
        private BigDecimal leftAmount;
        @ApiModelProperty("还款金额：单位元")
        @NotNull(message = "还款金额不能为空")
        private BigDecimal repayAmount;
    }

}
