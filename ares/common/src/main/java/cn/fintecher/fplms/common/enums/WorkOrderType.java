package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
/**
 * 工单类型枚举
 * @Description: 工单类型枚举
 * @Author: YongQi
 * @Date: 2020/5/26 15:05
 */
@Getter
public enum WorkOrderType implements EnumMessage {

    @ApiModelProperty("催收转办")
    COLLECTION_TRANSFER("COLLECTION_TRANSFER", "催收转办"),

    @ApiModelProperty("投诉安抚")
    COMPLAINT_APPEASEMENT("COMPLAINT_APPEASEMENT", "投诉安抚"),

    @ApiModelProperty("投诉处理")
    COMPLAINT_DEAL("COMPLAINT_DEAL", "投诉处理"),

    @ApiModelProperty("投诉材料上传")
    COMPLAINT_FILE_UPLOAD("COMPLAINT_FILE_UPLOAD", "投诉材料上传"),
    ;

    String code;

    String value;

    WorkOrderType(String code, String value) {
        this.code = code;
        this.value = value;
    }

}
