package cn.caijiajia.themis.dto.bo.mediate;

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
 * MedSumDataBo
 */
@Data
@ApiModel(value = "MedSumDataBo",description = "调解案件数据汇总")
public class MedSumDataBo {
    @ApiModelProperty("案件总数")
    private Integer caseCount;

    @ApiModelProperty("调解总金额")
    private BigDecimal sumAmount;

    @ApiModelProperty("申请人名称")
    private String applyName;
}
