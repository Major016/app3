package cn.caijiajia.themis.domain.asset;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * AssetCaseCountBo
 * @author qiumingli3368
 * @create 2020-05-08 16:01
 */
@Data
public class AssetCaseCountBo {
    @ApiModelProperty("批次号")
    private String batchNo;

    @ApiModelProperty("打标状态")
    private String tagStatus;

    @ApiModelProperty("债权主体")
    private String transferSubject;

    @ApiModelProperty("客户数")
    private Long customerCount;

    @ApiModelProperty("资产笔数")
    private Long caseCount;

    @ApiModelProperty("资产总额（元）")
    private BigDecimal totalUnpaidAmt;

    @ApiModelProperty("债转本金总额（元）")
    private BigDecimal totalUnpaidPrincipal;

    @ApiModelProperty("案件状态")
    private String caseStatus;
}
