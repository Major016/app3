package cn.caijiajia.aresplus.dto.resp.notary;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 还款信息返回类
 * @author liuyafei
 */
@Data
public class RePayInfoResponse{

    @ApiModelProperty(value = "还款时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date repayDate;

    @ApiModelProperty(value = "还款更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date repayUpdateDate;

    @ApiModelProperty(value = "还款金额")
    private BigDecimal repayAmount;

    @ApiModelProperty(value = "还款成功金额")
    private BigDecimal successAmount;

    @ApiModelProperty(value = "还款失败金额")
    private BigDecimal repayFailureAmount;

    @ApiModelProperty(value = "还款方式")
    private String repayType;

    @ApiModelProperty(value = "还款流水号")
    private String repayId;


}
