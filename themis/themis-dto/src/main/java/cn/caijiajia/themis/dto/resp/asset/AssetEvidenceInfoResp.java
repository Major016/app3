package cn.caijiajia.themis.dto.resp.asset;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * AssetEvidenceInfoResp.
 *
 */
@Data
@ApiModel("资处-证据材料列表响应实体")
public class AssetEvidenceInfoResp {
    @ApiModelProperty("id")
    private Long id;
    @ApiModelProperty("订单号")
    private String orderNo;
    @ApiModelProperty("文件类型")
    private String fileType;
    @ApiModelProperty("文件类型")
    private String fileTypeDesc;
    @ApiModelProperty("文件名")
    private String fileName;
}
