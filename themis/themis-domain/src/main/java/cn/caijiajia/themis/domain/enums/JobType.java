package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * JobType
 *
 * @author shijianpeng
 */
@Getter
public enum JobType {
    /**
     * job
     */
    LAW_CASE_INFO_IMPORT_JOB("LAW_CASE_INFO_IMPORT_JOB", "法诉案件信息导入Job"),
    LAW_REPAY_INFO_IMPORT_JOB("LAW_REPAY_INFO_IMPORT_JOB", "法诉还款信息导入Job"),
    LAW_EVIDENCE_INFO_IMPORT_JOB("LAW_EVIDENCE_INFO_IMPORT_JOB", "法诉证据导入Job"),
    LAW_BATCH_GENERATION_JOB("LAW_BATCH_GENERATION_JOB", "法诉案件批次生成Job"),
    LAW_AUTO_RECYCLE_JOB("LAW_AUTO_RECYCLE_JOB", "法诉自动回收Job"),
    CASE_TAG_COMPENSATE_JOB("CASE_TAG_COMPENSATE_JOB", "打标异常补偿Job"),
    ASSET_CASE_INFO_IMPORT_JOB("ASSET_CASE_INFO_IMPORT_JOB", "资处案件信息导入Job"),
    ASSET_REPAY_INFO_IMPORT_JOB("ASSET_REPAY_INFO_IMPORT_JOB", "资处还款信息导入Job"),
    ASSET_EVIDENCE_INFO_IMPORT_JOB("ASSET_EVIDENCE_INFO_IMPORT_JOB", "资处证据导入Job"),
    ASSET_BATCH_GENERATION_JOB("ASSET_BATCH_GENERATION_JOB", "资处案件批次生成Job"),
    ;

    private final String code;
    private final String desc;

    JobType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}
