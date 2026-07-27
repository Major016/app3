package cn.caijiajia.aresplus.dto.req.caseinfo;

import cn.caijiajia.collectionbase.model.BaseUserModel;
import com.alibaba.excel.annotation.format.NumberFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.Valid;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 协商还款新增
 *
 * @author shijianpeng
 */
@Data
public class ConsultRepaymentAddReq {
    @ApiModelProperty("客户号")
    @NotBlank(message = "客户号不能为空")
    private String caseNumber;
    @ApiModelProperty("客户剩余未还总额(单位:元)")
    @NotNull(message = "客户剩余未还总额不能为空")
    private BigDecimal totalUnpaidAmt;
    @ApiModelProperty("协商还款金额")
    @NotNull(message = "协商还款金额不能为空")
    private BigDecimal consultAmt;
    @ApiModelProperty("协商日期")
    @NotNull(message = "协商日期不能为空")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date consultDate;
    @ApiModelProperty("协商期数")
    @NotNull(message = "协商期数不能为空")
    private Integer consultPeriods;
    @ApiModelProperty("首期还款日")
    @NotNull(message = "首期还款日不能为空")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date firstRepayDate;
    @ApiModelProperty("说明")
    private String description;
    @ApiModelProperty("分期列表")
    @NotEmpty(message = "分期列表信息不能为空")
    @Valid
    private List<StageInfo> stageInfos;
    @ApiModelProperty("是否同意自动留案:Y-是，N-否")
    private String agreeLeaveCase;
    @ApiModelProperty(value = "当前用户信息", hidden = true)
    private BaseUserModel baseUserModel;

    /**
     * 分期
     */
    @Data
    public static class StageInfo {
        @ApiModelProperty("期数")
        @NotNull(message = "期数不能为空")
        @Min(value = 1)
        @Max(value = 60)
        private Integer consultPeriods;
        @ApiModelProperty("协商还款日")
        @DateTimeFormat(pattern = "yyyy-MM-dd")
        @NotNull(message = "协商还款日不能为空")
        private Date consultRepayDate;
        @ApiModelProperty("应还金额")
        @NotNull(message = "应还金额不能为空")
        private BigDecimal consultAmt;
    }
}
