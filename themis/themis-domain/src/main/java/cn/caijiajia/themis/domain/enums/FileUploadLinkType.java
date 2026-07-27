package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * The enum File upload link type.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/5
 */
@Getter
public enum FileUploadLinkType {
    /**
     * Case process info file upload link type.
     */
    CASE_PROCESS_INFO("CASE_PROCESS_INFO", "案件进展附件"),
    /**
     * Supplement lawsuit info file upload link type.
     */
    SUPPLEMENT_LAWSUIT_INFO("SUPPLEMENT_LAWSUIT_INFO", "补充材料"),
    /**
     * 调解案件申请结案文件
     */
    MED_CASE_INFO_APPLY_RESOLVED("MED_CASE_INFO_APPLY_RESOLVED", "调解案件申请结案文件"),
    /**
     * 资产包出让审批文件
     */
    ASSET_BATCH_SOLD_APPLY("ASSET_BATCH_SOLD_APPLY", "资产包出让审批文件"),
    ;
    private final String code;
    private final String desc;

    FileUploadLinkType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
