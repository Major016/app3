package cn.caijiajia.aresplus.dto.enums;

public enum RepayStatus implements EnumMessage {

    INIT("还款处理中"),
    INIT_ABORT("还款提交失败"),
    PRE_LOCK("还款待扣款"),
    PROCESSING("还款扣款中"),
    SUCCESS("还款成功"),
    PART_SUCCESS("部分还款成功"),
    FAILURE("还款失败");

    String value;

    RepayStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
