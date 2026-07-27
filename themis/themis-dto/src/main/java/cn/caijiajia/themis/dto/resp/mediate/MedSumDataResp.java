package cn.caijiajia.themis.dto.resp.mediate;

import cn.caijiajia.themis.dto.serializer.PriceToYuanSerializer;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * MedSumDataResp
 */
@Data
@ApiModel(value = "MedSumDataResp", description = "调解案件数据汇总")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MedSumDataResp {
    @ApiModelProperty("案件总数")
    private Integer caseCount;

    @ApiModelProperty("已分配案件总数(手工分案时，如果该字段大于0，则询问是否要换手)")
    private Long caseAllotCount;

    @ApiModelProperty("调解总金额")
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private BigDecimal sumAmount;

    @ApiModelProperty("申请人名称")
    private String applyName;

    @ApiModelProperty("调解中心")
    private String medCenterCode;
}
