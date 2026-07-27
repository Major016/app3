package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * Created by wugq on 2021/1/27 17:12
 */

public enum MessageVariableType implements EnumMessage {
    @ApiModelProperty("客户名称")
    RELATION_NAME,
    @ApiModelProperty("先生/女士")
    GENDER,
    @ApiModelProperty("称谓")
    APPELLATION,
    @ApiModelProperty("逾期统计日")
    INSERTTIME,
    @ApiModelProperty("产品名称")
    PRODUCTNAME,
    @ApiModelProperty("逾期天数")
    OVERDUEDAYS,
    @ApiModelProperty("逾期金额")
    OVERDUEAMOUNT,
    @ApiModelProperty("账户总金额")
    CASEMONEY,
    @ApiModelProperty("经办电话")
    HANDPHONE,
    @ApiModelProperty("默认扣款卡号后四位")
    DEFAULTCARDNUMBER,
    @ApiModelProperty("代还卡号")
    REPLACECARDNUMBER,
    @ApiModelProperty("客服电话")
    CUSTOMERTELPHONE,
    @ApiModelProperty("上一个还款日")
    PREPAYDATE
}
