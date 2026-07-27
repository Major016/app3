package cn.caijiajia.aresplus.domain.bo.caseinfo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * MedCaseInfoApprovalBo
 */
@Data
public class MedCaseInfoApprovalBo {

    @ApiModelProperty("调解结果")
    private String medStatusDesc;

    @ApiModelProperty("调解结果code")
    private String medStatusCode;

    @ApiModelProperty("结案结果")
    private String remark;

    @ApiModelProperty("案件总数")
    private Integer caseCount;

    @ApiModelProperty("调解总金额")
    private String sumAmount;

    @ApiModelProperty("调解结果列表")
    private List<MedCaseInfoDataBo> cases;

}
