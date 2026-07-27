package cn.caijiajia.aresplus.dto.req.caseinfo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
public class TelAllCasePoolRequestBase extends BaseCommonCaseBaseSearchRequest {

    private String ruleCategory;

    @ApiModelProperty("案件状态")
    private String collectionStatus;

}