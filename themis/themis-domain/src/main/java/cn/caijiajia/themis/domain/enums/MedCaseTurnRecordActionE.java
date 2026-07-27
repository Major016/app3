package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * med_case_turn_record表，字段action的枚举
 */
@Getter
public enum MedCaseTurnRecordActionE {
    /**
     * Aollcate med case turn record action e.
     */
    AOLLCATE("AOLLCATE", "分案"),
    /**
     * Mediation close med case turn record action e.
     */
    MEDIATION_CLOSE("MEDIATION_CLOSE", "结案"),
    /**
     * Overdue med case turn record action e.
     */
    OVERDUE("OVERDUE", "过期"),
    /**
     * 留案
     */
    LEAVE("LEAVE", "留案"),
    ;

    private final String code;
    private final String desc;

    MedCaseTurnRecordActionE(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * Gets by code.
     *
     * @param code the code
     * @return the by code
     */
    public static MedCaseTurnRecordActionE getByCode(String code) {
        for (MedCaseTurnRecordActionE value : MedCaseTurnRecordActionE.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
