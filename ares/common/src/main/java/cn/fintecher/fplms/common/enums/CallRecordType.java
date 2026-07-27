package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 呼叫类别（录音库）
 * @Description 呼叫类别（录音库）
 * @Date 2020/11/20 11:26
 **/
public enum CallRecordType implements EnumMessage{


    @ApiModelProperty("预测式外呼")
    PREDICTIVECALLOUT,

    @ApiModelProperty("手工外呼")
    MANUALCALLOUT,

    @ApiModelProperty("客户直接呼入")
    CUSTOMERCALLIN,

    @ApiModelProperty("客服转接呼入")
    CUSTOMERSERVICECALLIN,
    @ApiModelProperty("客服咨询呼入")
    CUSTOMERSECONSULTCALLIN;


    /**
     * findType
     * @param key key
     * @return String
     */
    public static String findType(String key) {
        switch (key) {
            case "9":
                return CallRecordType.PREDICTIVECALLOUT.name();
            case "3": case "7" : case "8" :
                return CallRecordType.MANUALCALLOUT.name();
            case "6":
                return CallRecordType.CUSTOMERSERVICECALLIN.name();

            case "2":
                return CallRecordType.CUSTOMERCALLIN.name();
            case "20":
                return CallRecordType.CUSTOMERSECONSULTCALLIN.name();
            default:
                return null;
        }
    }


}
