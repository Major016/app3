package cn.caijiajia.aresplus.domain.vo.caseinfo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


import java.util.List;

@Data
@ApiModel(value = "NextCaseInfoQueryVo", description = "案件下一个请求VO")
public class NextCaseInfoQueryVo extends AbstractMutiCaseInfoQueryVo {

    @ApiModelProperty(value = "userId列表")
    private List<Long> userIds;

    @ApiModelProperty("现在的案件")
    private String currentCaseNumber;

    @ApiModelProperty(value = "组别号")
    private String deptNo;

    @ApiModelProperty(value = "机构号")
    private String companyCode;

    @ApiModelProperty(value = "经办代号")
    private String currentCollectorCode;

    @ApiModelProperty(value = "主催id")
    private String currentCollectorId;

    @ApiModelProperty(value = "助催id")
    private String assistCollectorId;

}
