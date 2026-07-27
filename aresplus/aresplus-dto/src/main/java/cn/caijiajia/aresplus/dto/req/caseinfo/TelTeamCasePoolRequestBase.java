package cn.caijiajia.aresplus.dto.req.caseinfo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
public class TelTeamCasePoolRequestBase extends BaseCommonCaseBaseSearchRequest {

    private String ruleCategory;

    @ApiModelProperty("来源")
    private String source;

    @ApiModelProperty(value = "催收达成")
    private String collectionAchieve;
}