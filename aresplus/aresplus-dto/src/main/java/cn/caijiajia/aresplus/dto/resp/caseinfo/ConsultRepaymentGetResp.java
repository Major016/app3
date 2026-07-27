package cn.caijiajia.aresplus.dto.resp.caseinfo;

import cn.caijiajia.aresplus.dto.serializer.PriceFormatSerializer;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 协商还款详情
 *
 * @author shijianpeng
 */
@Data
public class ConsultRepaymentGetResp {
    @ApiModelProperty("id")
    private String id;
    @ApiModelProperty("客户剩余未还总额(单位:元)")
    @JSONField(serializeUsing = PriceFormatSerializer.class)
    private BigDecimal totalUnpaidAmt;
    @ApiModelProperty("协商还款金额(单位:元)")
    @JSONField(serializeUsing = PriceFormatSerializer.class)
    private BigDecimal consultAmt;
    @ApiModelProperty("减免金额(单位:元)")
    @JSONField(serializeUsing = PriceFormatSerializer.class)
    private BigDecimal exemptionAmt;
    @ApiModelProperty("协商日期")
    @JSONField(format = "yyyy-MM-dd")
    private Date consultDate;
    @ApiModelProperty("协商还款金额占剩余未还本金比例")
    private String consultAmtProportion;
    @ApiModelProperty("协商期数")
    private Integer consultPeriods;
    @ApiModelProperty("首期还款日")
    @JSONField(format = "yyyy-MM-dd")
    private Date firstRepayDate;
    @ApiModelProperty("说明")
    private String description;
    @ApiModelProperty("分期明细")
    private List<ConsultRepaymentDetailResp> stageInfos;

    /**
     * 协商还款明细响应
     *
     * @author shijianpeng
     */
    @Data
    public static class ConsultRepaymentDetailResp {
        @ApiModelProperty("明细id")
        private String detailId;
        @ApiModelProperty("期数(第几期)")
        private Integer consultPeriods;
        @ApiModelProperty("协商还款日")
        @JSONField(format = "yyyy-MM-dd")
        private Date consultRepayDate;
        @ApiModelProperty("应还金额")
        @JSONField(serializeUsing = PriceFormatSerializer.class)
        private BigDecimal consultAmt;
        @ApiModelProperty("状态")
        private String repayStatus;
        @ApiModelProperty("状态描述")
        private String repayStatusDesc;
    }
}
