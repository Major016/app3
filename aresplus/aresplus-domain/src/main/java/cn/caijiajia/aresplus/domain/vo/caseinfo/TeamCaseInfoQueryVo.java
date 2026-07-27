package cn.caijiajia.aresplus.domain.vo.caseinfo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 团队案件池从 ares 迁移到 aresPlus
 * @author wudi
 */
@Data
@ApiModel(value = "TeamCaseInfoQueryVo", description = "团队案件池请求VO")
public class TeamCaseInfoQueryVo extends AbstractMutiCaseInfoQueryVo {

    @ApiModelProperty(value = "组别号")
    private String deptNo;

    @ApiModelProperty(value = "所属机构")
    private Long deptId;

    @ApiModelProperty(value = "机构号")
    private String companyCode;

    @ApiModelProperty(value = "经办代号")
    private String currentCollectorCode;

    @ApiModelProperty(value = "主催id")
    private String currentCollectorId;

    @ApiModelProperty(value = "助催id")
    private String assistCollectorId;

     @ApiModelProperty(value = "停催状态 YES是 NO否")
    private String stopCollectionStatus;
}
