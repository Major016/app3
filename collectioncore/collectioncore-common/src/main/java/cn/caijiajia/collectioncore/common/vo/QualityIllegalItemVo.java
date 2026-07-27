package cn.caijiajia.collectioncore.common.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wdy
 * @date 2022-02-21
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QualityIllegalItemVo {

    @ApiModelProperty("违规项编码")
    private String illegalItemCode;

    @ApiModelProperty("违规项名称")
    private String illegalItemName;

    @ApiModelProperty("违规等级")
    private Integer illegalLevel;

    @ApiModelProperty("质检单号")
    private String qualityOrderNo;

    @ApiModelProperty("质检项标记")
    private String qualityItemFlag;
}
