package cn.caijiajia.themis.dto.resp.mediate;

import cn.caijiajia.themis.dto.serializer.PriceToYuanSerializer;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 调解案件池-留案统计
 *
 * @author shijianpeng
 */
@Data
public class MedLeaveCountResp {
    @ApiModelProperty("申请人名称")
    private String applyName;

    @ApiModelProperty("案件总数")
    private Integer caseCount;

    @ApiModelProperty("调解总金额")
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private BigDecimal sumAmount;

    @ApiModelProperty("调解截至日期")
    @JSONField(format = "yyyy-MM-dd")
    private Date medExpiryDate;
}