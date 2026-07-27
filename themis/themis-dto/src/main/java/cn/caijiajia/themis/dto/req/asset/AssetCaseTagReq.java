package cn.caijiajia.themis.dto.req.asset;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.math.BigDecimal;


/**
 * AssetCaseTagReq
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(value = "AssetCaseTagReq", description = "案件打标操作请求")
public class AssetCaseTagReq extends AssetCaseInfoQueryReq {
    private static final long serialVersionUID = -9016673291879833930L;
    @ApiModelProperty("打标类型")
    @NotBlank(message = "打标类型不能为空")
    private String tagType;

    @ApiModelProperty("批次号")
    private String batchNo;

    @ApiModelProperty("受让主体")
    private String assignedSubject;

    @ApiModelProperty("客户数")
    private Long customerCount;

    @ApiModelProperty("资产笔数")
    private Long caseCount;

    @ApiModelProperty("资产总额（元）")
    private BigDecimal totalUnpaidPrincipal;

    @ApiModelProperty("债转本金总额（元）")
    private BigDecimal totalUnpaidAmt;
}

