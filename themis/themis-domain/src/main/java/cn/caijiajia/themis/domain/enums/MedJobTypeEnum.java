package cn.caijiajia.themis.domain.enums;

/**
 * 调解job类型枚举
 *
 * @author shijianpeng
 */
public enum MedJobTypeEnum {
    /**
     * 调解案件过期
     */
    MED_OVERDUE_JOB,
    /**
     * 调解案件自动结案
     */
    MED_STRATEGY_RESOLVED_JOB,
    /**
     * 调解策略分案
     */
    MED_DECISION_JOB,
    /**
     * 调解立案
     */
    MED_FILING_JOB,
    /**
     * 调解联系人导入
     */
    MED_CONTACT_INFO_IMPORT_JOB,
    /**
     * 调解订单导入
     */
    MED_ORDER_INFO_IMPORT_JOB,
    /**
     * 调解分案
     */
    MED_DISTRIBUTE_JOB,

    /**
     * 调解协议生成
     */
    MED_CONTRACT_JOB,

    /**
     * 调解oss生成
     */
    MED_GENERATE_OSS_JOB;
}
