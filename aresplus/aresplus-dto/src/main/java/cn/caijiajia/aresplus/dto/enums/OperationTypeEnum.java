package cn.caijiajia.aresplus.dto.enums;

import lombok.Getter;

/**
 * 呼叫类型枚举
 * @author xiongzixuan
 */
@Getter
public enum OperationTypeEnum implements EnumMessage {

    /**
     * 追加
     */
    ADD("ADD","追加"),
    /**
     * 覆盖
     */
    COVER("COVER","覆盖");

    private String code;

    private String desc;

    OperationTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
