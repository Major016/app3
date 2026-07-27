package cn.caijiajia.themis.dto.req.asset;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * AssetBatchSoldReq
 *
 * @author shijianpeng
 */
@Data
@ApiModel(value = "AssetBatchSoldReq", description = "资产包出让操作请求")
public class AssetBatchSoldReq {
    @ApiModelProperty("批次号")
    @NotBlank(message = "批次号不为空")
    private String batchNo;

    @ApiModelProperty("公司Code")
    @NotBlank(message = "公司Code不为空")
    private String companyCode;

    @ApiModelProperty("受让主体Id")
    @NotNull(message = "受让主体Id不为空")
    private Long assignedSubjectId;

    @ApiModelProperty("打款金额")
    @NotNull(message = "打款金额不为空")
    private BigDecimal paymentAmount;

    @ApiModelProperty("备注")
    @NotBlank(message = "备注不为空")
    private String remark;

    @ApiModelProperty("附件文件Id")
    @NotBlank(message = "附件文件Id不为空")
    private String fileIdEn;
}
