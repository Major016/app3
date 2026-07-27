package cn.fintecher.fplms.common.enums;

/**
 * AdjustExceedEnum
 */
public enum AdjustExceedEnum implements EnumMessage {

    O("O", "只查询逾期的分期"),
    U("U", "逾期计划及M0当期"),
    A("A", "全部"),
    ;

    String code;

    String desc;

    AdjustExceedEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }


    /**
     * findAdjustExceedEnum
     *
     * @param code code
     * @return AdjustExceedEnum
     */
    public static AdjustExceedEnum findAdjustExceedEnum(String code){
        switch (code) {
            case "O":
                return AdjustExceedEnum.O;
            case "U":
                return AdjustExceedEnum.U;
            case "A":
                return AdjustExceedEnum.A;
            default:
                return null;
        }
    }

}
