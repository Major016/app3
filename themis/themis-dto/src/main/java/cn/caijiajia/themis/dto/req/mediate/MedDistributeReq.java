package cn.caijiajia.themis.dto.req.mediate;


import cn.caijiajia.themis.dto.serializer.PriceToFenSerializer;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @Author qiumingli3368
 * @Description：MedDistributeReq
 * @Date 2024/7/30
 */
@Data
@ApiModel(value = "MedDistributeReq",description = "调解案件分案")
public class MedDistributeReq implements Serializable {

    private static final long serialVersionUID = -8487198425746564978L;

    @ApiModelProperty("页面查询条件")
    private MediateCaseInfoQueryReq query;

    @ApiModelProperty("分配方式")
    @NotEmpty(message = "分配方式不能为空")
    private String distributionMde;

    @ApiModelProperty("userIds")
    @NotEmpty(message = "userIds不能为空")
    private List<Long> userIds;

    @ApiModelProperty("案件总数")
    @NotNull(message = "案件总数")
    private Integer caseCount;

    @ApiModelProperty("调解总金额")
    @NotNull(message = "调解总金额")
    @JSONField(deserializeUsing = PriceToFenSerializer.class)
    private BigDecimal sumAmount;

    @ApiModelProperty("案件流水号")
    private List<String> medSerials;
}
