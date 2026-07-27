package cn.fintecher.fplms.service.model.request;

import cn.caijiajia.collectionbase.enums.RuleCategory;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 案件敏感信息查询入参
 *
 * @author shijianpeng
 */
@Data
public class CaseSensitiveReq {
    @ApiModelProperty("id")
    private Long id;
    @ApiModelProperty("客户号")
    private String caseNumber;
    @ApiModelProperty("uid")
    private String uid;
    @ApiModelProperty("银行卡Id")
    private String cardId;
    @ApiModelProperty("图片Id")
    private String imgId;
    @ApiModelProperty("图片类型")
    private String imageType;
    @ApiModelProperty(value = "客户端IP", hidden = true)
    private String clientIp;
    @ApiModelProperty(value = "属性", hidden = true)
    private String attribute;
    @ApiModelProperty(value = "ruleCategory", hidden = true)
    private RuleCategory ruleCategory;
}