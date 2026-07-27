package cn.caijiajia.aresplus.dto.resp.caseinfo;

import cn.caijiajia.aresplus.dto.serializer.PriceFormatSerializer;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 协商还款自动计算信息查询接口返回参数
 *
 * @author shijianpeng
 */
@Data
public class ConsultRepaymentAutoCalculateResp {
    @ApiModelProperty("客户剩余未还总额(单位:元)")
    @JSONField(serializeUsing = PriceFormatSerializer.class)
    private BigDecimal totalUnpaidAmt;
    @ApiModelProperty("减免金额(单位:元)")
    @JSONField(serializeUsing = PriceFormatSerializer.class)
    private BigDecimal exemptionAmt;
    @ApiModelProperty("协商还款金额占未还本金比例")
    private String consultAmtProportion;
    @ApiModelProperty("首期还款日最大天数限制")
    private Integer consultFirstPayDateNumLimit;
    @ApiModelProperty("id")
    private String id;
    @ApiModelProperty("还款状态")
    private String repayStatus;
}
