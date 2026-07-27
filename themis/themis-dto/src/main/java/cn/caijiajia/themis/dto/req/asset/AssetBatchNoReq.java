package cn.caijiajia.themis.dto.req.asset;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * AssetBatchNoReq
 *
 * @author shijianpeng
 */
@Data
@ApiModel(value = "AssetBatchNoReq", description = "资产包批次号请求")
public class AssetBatchNoReq {
    @ApiModelProperty("批次号")
    @NotBlank(message = "批次号不为空")
    private String batchNo;
}
