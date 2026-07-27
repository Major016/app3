package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * AssetImportType
 *
 * @author qiumingli3368
 */
@Getter
public enum AssetImportType {
    /**
     * Asset evidence info import asset import type.
     */
    ASSET_EVIDENCE_INFO_IMPORT("AssetEvidenceInfoImport", "证据材料导入"),
    /**
     * Asset case info import asset import type.
     */
    ASSET_CASE_INFO_IMPORT("AssetCaseInfoImport", "案件信息导入"),
    /**
     * Asset repay info import asset import type.
     */
    ASSET_REPAY_INFO_IMPORT("AssetRepayInfoImport", "还款信息导入"),
    ;

    private final String code;
    private final String desc;

    AssetImportType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}
