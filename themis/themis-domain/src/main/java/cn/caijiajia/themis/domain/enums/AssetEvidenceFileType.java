package cn.caijiajia.themis.domain.enums;

import cn.caijiajia.themis.domain.constant.Constants;
import lombok.Getter;

/**
 * AssetEvidenceFileType
 *
 * @author shijianpeng
 */
@Getter
public enum AssetEvidenceFileType {
    /**
     * 证据材料类型
     */
    ID_CARD_FRONT("ID_CARD_FRONT", "身份证正面", Constants.USER_DIM, "身份证正面.jpg"),
    /**
     * Id card back Asset evidence file type.
     */
    ID_CARD_BACK("ID_CARD_BACK", "身份证反面", Constants.USER_DIM, "身份证反面.jpg"),
    /**
     * Living photo Asset evidence file type.
     */
    LIVING_PHOTO("LIVING_PHOTO", "活体照片", Constants.USER_DIM, "活体材料.jpg"),
    /**
     * Loan contract Asset evidence file type.
     */
    LOAN_CONTRACT("LOAN_CONTRACT", "借款合同", Constants.ORDER_DIM, "借款合同.pdf"),
    /**
     * Guarantee contract Asset evidence file type.
     */
    GUARANTEE_CONTRACT("GUARANTEE_CONTRACT", "担保合同", Constants.ORDER_DIM, "担保合同.pdf"),
    /**
     * Loan certificate Asset evidence file type.
     */
    LOAN_CERTIFICATE("LOAN_CERTIFICATE", "放款凭证", Constants.ORDER_DIM, "放款凭证.pdf"),
    /**
     * Compensation certificate Asset evidence file type.
     */
    COMPENSATION_CERTIFICATE("COMPENSATION_CERTIFICATE", "代偿凭证", Constants.ORDER_DIM, "代偿凭证.pdf");

    private final String code;
    private final String desc;
    private final String dim;
    private final String fileName;

    AssetEvidenceFileType(String code, String desc, String dim, String fileName) {
        this.code = code;
        this.desc = desc;
        this.dim = dim;
        this.fileName = fileName;
    }

    /**
     * Get by code Asset evidence file type.
     *
     * @param code the code
     * @return the Asset evidence file type
     */
    public static AssetEvidenceFileType getByCode(String code) {
        for (AssetEvidenceFileType value : AssetEvidenceFileType.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

    /**
     * Gets desc by code.
     *
     * @param code the code
     * @return the desc by code
     */
    public static String getDescByCode(String code) {
        AssetEvidenceFileType item = getByCode(code);
        if (item == null) {
            return code;
        }
        return item.getDesc();
    }

}
