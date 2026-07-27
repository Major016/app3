package cn.caijiajia.themis.dto.req.asset;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * AssetBatchPacketReq
 *
 * @author shijianpeng
 */
@Data
@ApiModel(value = "AssetBatchPacketReq", description = "资产包封包操作请求")
public class AssetBatchPacketReq {
    @ApiModelProperty("批次号")
    @NotBlank(message = "批次号不为空")
    private String batchNo;

    @ApiModelProperty("备注")
    private String remark;
}
