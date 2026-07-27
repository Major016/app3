package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

public enum WorkOrderTaskType implements EnumMessage {


    @ApiModelProperty("线下入账")
    OFFLINE_ACCOUNT,

    @ApiModelProperty("停催")
    STOP,

    @ApiModelProperty("其他")
    OTHER,

    @ApiModelProperty("逾期协商还款")
    OVERDUE_NEGOTIATION,

    @ApiModelProperty("未逾期协商还款")
    NEGOTIATION_NOT_OVERDUE,

    @ApiModelProperty("BQA标签提前结清")
    BQA,

    @ApiModelProperty("委托律师/第三方进线")
    LAWYER,

    @ApiModelProperty("第三人代还")
    THIRD_REPAY,

    @ApiModelProperty("核实催收短信/电话")
    VERIFY,

    @ApiModelProperty("敏感信息未备注")
    SENSITIVE_INFORMATION_NOT_COMMENTED,

    @ApiModelProperty("停催未执行")
    STOP_NOT_EXECUTED,

    @ApiModelProperty("投诉倾向安抚不成功")
    UNSUCCESSFUL_APPEASEMENT,

    @ApiModelProperty("投诉倾向未安抚")
    UNAPPEASED,

    @ApiModelProperty("投诉倾向主任安抚不成功")
    DIRECTOR_UNSUCCESSFUL_APPEASEMENT,

    @ApiModelProperty("开具结清证明")
    ISSUE_A_CERTIFICATE_OF_SETTLEMENT,

    @ApiModelProperty("核实结清情况")
    VERIFY_THE_SETTLEMENT,

    @ApiModelProperty("遗留事项")
    REMAIN_MATTER,

    @ApiModelProperty("客户投诉")
    CUSTOMER_COMPLAINT,
}
