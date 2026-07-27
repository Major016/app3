package cn.caijiajia.aresplus.dto.req.caseinfo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
public class TelPersonalCasePoolRequestBase extends BaseCommonCaseBaseSearchRequest {

    @ApiModelProperty("用户uid")
    private String uid;

    @ApiModelProperty("属性：NORMAL-普通 HELP-协催")
    private String attribute;

    private String ruleCategory;

    private String source;

    @ApiModelProperty(value = "催收达成")
    private String collectionAchieve;
}