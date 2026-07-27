package cn.caijiajia.aresplus.dto.req.caseinfo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
public class TelNextCasePoolRequestBase extends BaseCommonCaseBaseSearchRequest {

    @ApiModelProperty("案件池：1个人 2团队")
    private int type;

    @ApiModelProperty("当前客户号")
    private String currentCaseNumber;

    @ApiModelProperty("用户uid")
    private String uid;

    @ApiModelProperty("属性：NORMAL-普通 HELP-协催")
    private String attribute;

    private String ruleCategory;

    private String source;

    @ApiModelProperty(value = "催收达成 N-未完成 Y-已完成")
    private String collectionAchieve;
}