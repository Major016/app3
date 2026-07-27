package cn.caijiajia.aresplus.dto.enums;

import lombok.Getter;

/**
 * The enum Work order type.
 *
 * @author shijianpeng
 */
@Getter
public enum WorkOrderType implements EnumMessage {
    /**
     * 催收转办
     */
    COLLECTION_TRANSFER("COLLECTION_TRANSFER", "催收转办"),
    /**
     * 投诉安抚
     */
    COMPLAINT_APPEASEMENT("COMPLAINT_APPEASEMENT", "投诉安抚"),
    /**
     * 投诉处理
     */
    COMPLAINT_DEAL("COMPLAINT_DEAL", "投诉处理"),
    /**
     * 投诉材料上传
     */
    COMPLAINT_FILE_UPLOAD("COMPLAINT_FILE_UPLOAD", "投诉材料上传"),
    ;

    private final String code;
    private final String value;

    WorkOrderType(String code, String value) {
        this.code = code;
        this.value = value;
    }

    /**
     * Gets by code.
     *
     * @param code the code
     * @return the by code
     */
    public static WorkOrderType getByCode(String code) {
        for (WorkOrderType workOrderType : WorkOrderType.values()) {
            if (workOrderType.getCode().equals(code)) {
                return workOrderType;
            }
        }
        return null;
    }

}
