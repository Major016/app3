package cn.caijiajia.aresplus.dto.enums.negotiate;

import lombok.Getter;

@Getter
public enum ContractTermStatus {

    U("U", "未到期"),
    O("O", "已逾期"),
    C("C", "已代偿"),
    R("R", "已退汇"),
    S("S", "已还款"),
    X("X", "未到期还款"),
    A("A", "退货结清");

    private final String code;
    private final String desc;

    ContractTermStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }


    public static ContractTermStatus getByCode(String code) {
        for (ContractTermStatus item : ContractTermStatus.values()) {
            if (item.getCode().equals(code)) {
                return item;
            }
        }
        return null;
    }

}
