package cn.caijiajia.collectioncore.domain.enums;

import lombok.AllArgsConstructor;

import java.util.stream.Stream;

@AllArgsConstructor
public enum WorkPhoneMsgEnum {
    Success(1,"success"),
    Fail(0,"fail");
    private Integer code;
    private String msg;

    WorkPhoneMsgEnum(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }

    public static WorkPhoneMsgEnum valueOf(Integer code) {
        return Stream.of(WorkPhoneMsgEnum.values()).filter(type -> code == type.getCode())
                .findFirst().orElse(null);
    }
}
