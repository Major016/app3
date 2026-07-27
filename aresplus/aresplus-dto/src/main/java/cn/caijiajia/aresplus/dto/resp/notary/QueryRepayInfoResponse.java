package cn.caijiajia.aresplus.dto.resp.notary;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.UUID;


@Data
public class QueryRepayInfoResponse{

    @ApiModelProperty("状态码")
    private Integer code = 200;

    @ApiModelProperty("错误消息")
    private String msg = "success";

    @ApiModelProperty("数据")
    private DateInfo data;

    @ApiModelProperty("请求ID")
    private String requestId = UUID.randomUUID().toString();

    @ApiModelProperty("时间戳")
    private Long timestamp = new Date().getTime();



    @Data
    public static class DateInfo{
        @ApiModelProperty("执行证书业务ID")
        private String busId;

        @ApiModelProperty("逾期日期")
        @JSONField(format = "yyyy-MM-dd HH:mm:ss")
        private Date overdueTime;

        @ApiModelProperty("账龄（单位：天）")
        private Integer accountReceivableAge;

        @ApiModelProperty("逾期阶段")
        private String overduePhase;

        @ApiModelProperty("借款人姓名")
        private String name;

        @ApiModelProperty("借据号")
        private String iouId;

        @ApiModelProperty("借据账单状态（不做定义，如实传参）")
        private String iousStatus;

        @ApiModelProperty("账单更新日期")
        @JSONField(format = "yyyy-MM-dd HH:mm:ss")
        private Date iousTime;

        @ApiModelProperty("剩余本金（清贷本金，即查询当前的借款本金余额）")
        private BigDecimal bjye;

        @ApiModelProperty("违约金余额（清贷违约金），固定传参：0.00")
        private BigDecimal wyjye = new BigDecimal("0.00");

        @ApiModelProperty("利息余额（清贷利息），固定传参：0.00")
        private BigDecimal lxye = new BigDecimal("0.00");

        @ApiModelProperty("其他费用余额（清贷其他费用），固定传参：0.00")
        private BigDecimal qtfyye = new BigDecimal("0.00");

        @ApiModelProperty("还款明细")
        private List<RepaymentStatus> repaymentStatus;

    }

    @Data
    public static class RepaymentStatus{

        @ApiModelProperty("还款时间")
        @JSONField(format = "yyyy-MM-dd HH:mm:ss")
        private Date hkTime;

        @ApiModelProperty("入账时间")
        @JSONField(format = "yyyy-MM-dd HH:mm:ss")
        private Date rzTime;

        @ApiModelProperty("交易金额")
        private BigDecimal hkje;

        @ApiModelProperty("交易类型")
        private String hklx;

        @ApiModelProperty("交易描述（不做定义，如实传参）")
        private String hkms;

    }


}
