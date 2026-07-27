package cn.caijiajia.themis.dto.resp.law;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;


/**
 * The type Consult repayment detail resp.
 *
 * @author andone1024
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "StageInfo",description = "协商分期明细实体")
public class ConsultRepaymentDetailResp {

        @ApiModelProperty("明细id")
        private Long detailId;

        @ApiModelProperty("期数(第几期)")
        private Integer consultPeriods;

        @ApiModelProperty("协商还款日")
        @JSONField(format = "yyyy-MM-dd")
        private Date consultRepayDate;

        @ApiModelProperty("应还金额")
        private BigDecimal consultAmt;

        @ApiModelProperty("状态")
        private String repayStatus;

        @ApiModelProperty("状态")
        private String repayStatusDesc;

        @ApiModelProperty("还款流水号")
        private String repayNo;





}
