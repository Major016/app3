package cn.caijiajia.aresplus.dto.resp.notary;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 协议生成还款计划返回类
 * @author liuyafei
 */
@Data
public class QueryNotaryListResponse extends NotaryOrderInfoResponse {

    @ApiModelProperty(value = "id")
    private Long id;

    @ApiModelProperty(value = "流水号")
    private String businessNo;

    @ApiModelProperty(value = "订单号")
    private String orderNo;

    @ApiModelProperty(value = "公证申请编号")
    private String applyBusId;

    @ApiModelProperty(value = "公证执行编号")
    private String executeBusId;

    @ApiModelProperty(value = "申请时间")
    @JSONField(format = "yyyy-MM-dd HH:mm")
    private Date applyAt;

    @ApiModelProperty(value = "执行时间")
    @JSONField(format = "yyyy-MM-dd HH:mm")
    private Date executeAt;

    @ApiModelProperty(value = "业务状态")
    private String status;

    @ApiModelProperty(value = "发起理由")
    private String remark;

    @ApiModelProperty(value = "本金")
    private BigDecimal unpaidPrincipal;

    @ApiModelProperty(value = "利息")
    private BigDecimal interest;

    @ApiModelProperty(value = "罚息")
    private BigDecimal fee;

    @ApiModelProperty(value = "违约金")
    private BigDecimal lateFee;

    @ApiModelProperty(value = "其他费用")
    private BigDecimal otherFee;

    @ApiModelProperty(value = "还款总金额")
    private BigDecimal unpaidAmount;

    @ApiModelProperty(value = "业务场景")
    private String businessScene;

    @ApiModelProperty(value = "业务模式:guarantee 融担,loan 小贷")
    private String businessMode;

    @ApiModelProperty(value = "申请理由")
    private String applyReason;


}
