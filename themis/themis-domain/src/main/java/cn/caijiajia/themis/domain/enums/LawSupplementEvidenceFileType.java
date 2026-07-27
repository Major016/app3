package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * 补充证据类型
 *
 * @author shijianpeng
 */
@Getter
public enum LawSupplementEvidenceFileType {
    /**
     * 补充证据类型
     */
    ID_CARD_FRONT("ID_CARD_FRONT", "身份证正面"),
    /**
     * Id card back law supplement evidence file type.
     */
    ID_CARD_BACK("ID_CARD_BACK", "身份证反面"),
    /**
     * Loan contract law supplement evidence file type.
     */
    LOAN_CONTRACT("LOAN_CONTRACT", "借款合同"),
    /**
     * Guarantee contract law supplement evidence file type.
     */
    GUARANTEE_CONTRACT("GUARANTEE_CONTRACT", "担保合同"),
    /**
     * Loan certificate law supplement evidence file type.
     */
    LOAN_CERTIFICATE("LOAN_CERTIFICATE", "放款凭证"),
    /**
     * Compensation certificate law supplement evidence file type.
     */
    COMPENSATION_CERTIFICATE("COMPENSATION_CERTIFICATE", "代偿凭证"),
    /**
     * Business license law supplement evidence file type.
     */
    BUSINESS_LICENSE("BUSINESS_LICENSE", "营业执照"),
    /**
     * Financial license law supplement evidence file type.
     */
    FINANCIAL_LICENSE("FINANCIAL_LICENSE", "金融许可证"),
    /**
     * Debt transfer agreement law supplement evidence file type.
     */
    DEBT_TRANSFER_AGREEMENT("DEBT_TRANSFER_AGREEMENT", "债转协议"),
    /**
     * Debt transfer sms receipt law supplement evidence file type.
     */
    DEBT_TRANSFER_SMS_RECEIPT("DEBT_TRANSFER_SMS_RECEIPT", "债转短信回执"),
    /**
     * Debt transfer confirmation letter law supplement evidence file type.
     */
    DEBT_TRANSFER_CONFIRMATION_LETTER("DEBT_TRANSFER_CONFIRMATION_LETTER", "债转确认函"),
    /**
     * Other law supplement evidence file type.
     */
    OTHER("OTHER", "其他"),
    ;

    private final String code;
    private final String desc;

    LawSupplementEvidenceFileType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * Gets by code.
     *
     * @param code the code
     * @return the by code
     */
    public static LawSupplementEvidenceFileType getByCode(String code) {
        for (LawSupplementEvidenceFileType value : LawSupplementEvidenceFileType.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

}
