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
/**
 * @Author qiumingli3368
 * @Description
 * @Date 2024/7/30
 */
@Data
@ApiModel(value = "MedCloseReq",description = "调解案件结案")
public class MedCloseReq implements Serializable {

    private static final long serialVersionUID = -8487198425746563978L;

    @ApiModelProperty("页面查询条件")
    private MediateCaseInfoQueryReq query;

    @ApiModelProperty("调解结果")
    @NotEmpty(message = "调解结果不能为空")
    private String medStatus;

    @ApiModelProperty("文件id")
    private String fileIdEn;

    @ApiModelProperty("结案结果")
    @NotEmpty(message = "结案说明不能为空")
    private String remark;

    @ApiModelProperty("案件总数")
    @NotNull(message = "案件总数")
    private Integer caseCount;

    @ApiModelProperty("调解总金额")
    @NotNull(message = "调解总金额")
    @JSONField(deserializeUsing = PriceToFenSerializer.class)
    private BigDecimal sumAmount;

    @ApiModelProperty("案件流水号：存在就是单个案件结案")
    private String medSerial;
}
