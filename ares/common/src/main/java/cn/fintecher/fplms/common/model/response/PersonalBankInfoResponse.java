package cn.fintecher.fplms.common.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author
 */
@Data
public class PersonalBankInfoResponse {

    @ApiModelProperty(notes = "客户ID")
    private Long personalId;

    @ApiModelProperty("约定还款扣款账户姓名")
    private String deductionName;

    @ApiModelProperty("约定还款扣款账户")
    private String cardNumber;

    @ApiModelProperty("开户行名称")
    private String depositBank;

    @ApiModelProperty("客户来源")
    private String personalSource;

    @ApiModelProperty("来源渠道")
    private String channel;

    @ApiModelProperty("推荐人")
    private String referrer;

    @ApiModelProperty("推荐支行")
    private String recommendBranch;


}
