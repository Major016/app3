package cn.caijiajia.aresplus.dto.req.repay;

import cn.caijiajia.collectionbase.model.BaseUserModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * OfflineRepayApplyEnjoyReq
 *
 * @author shijianpeng
 */
@Data
public class OfflineRepayApplyEnjoyReq {
    @ApiModelProperty(value = "客户号")
    @NotBlank(message = "客户号不能为空")
    private String caseNumber;

    // 账单类
    @ApiModelProperty("应还金额：单位元")
    @NotNull(message = "应还金额不能为空")
    private BigDecimal leftAmount;
    @ApiModelProperty("还款金额：单位元")
    @NotNull(message = "还款金额不能为空")
    private BigDecimal repayAmount;
    @ApiModelProperty(value = "账单明细")
    @NotEmpty(message = "账单明细不能为空")
    private List<EnjoyInfo> enjoyInfos;

    @ApiModelProperty(value = "当前登录用户信息", hidden = true)
    @NotNull(message = "当前登录用户信息不能为空")
    private BaseUserModel baseUserModel;

    /**
     * 账单明细
     **/
    @Data
    public static class EnjoyInfo {
        @ApiModelProperty(value = "账单号")
        @NotBlank(message = "账单号不能为空")
        private String stmtNo;
    }
}
