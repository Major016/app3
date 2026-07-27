package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * med_case_turn_record表，字段turn_type的枚举
 */
@Getter
public enum MedCaseTurnRecordTurnTypeE {
    /**
     * Turn in med case turn record turn type e.
     */
    TURN_IN("TURN_IN", "转入"),
    /**
     * Turn out med case turn record turn type e.
     */
    TURN_OUT("TURN_OUT", "转出"),
    ;

    private final String code;
    private final String desc;

    MedCaseTurnRecordTurnTypeE(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * Gets by code.
     *
     * @param code the code
     * @return the by code
     */
    public static MedCaseTurnRecordTurnTypeE getByCode(String code) {
        for (MedCaseTurnRecordTurnTypeE value : MedCaseTurnRecordTurnTypeE.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
