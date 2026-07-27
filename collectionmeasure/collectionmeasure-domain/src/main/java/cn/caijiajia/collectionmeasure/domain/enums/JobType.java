package cn.caijiajia.collectionmeasure.domain.enums;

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
    BASE_INDICATORS_IMPORT_JOB("BASE_INDICATORS_IMPORT_JOB", "绩效宽表基础指标导入Job"),
    PERFORM_DATA_IMPORT_JOB("PERFORM_DATA_IMPORT_JOB", "绩效指标中心数据导入Job"),
    QUEUE_TARGET_IMPORT_JOB("QUEUE_TARGET_IMPORT_JOB", "绩效目标导入Job"),
    PLAN_PROCESS_TASK_INIT("PLAN_PROCESS_TASK_INIT", "方案实跑任务初始化Job"),
    PLAN_PROCESS_TASK_RUN("PLAN_PROCESS_TASK_RUN", "方案实跑任务执行Job"),
    FEE_CHECK_INFO_IMPORT_JOB("FEE_CHECK_INFO_IMPORT_JOB", "账单生成Job"),
    CALCULATE_STATEMENT_ACCOUNT_JOB("CALCULATE_STATEMENT_ACCOUNT_JOB", "对账单生成Job"),
    FEE_CHECK_INFO_MIDDLE_JOB("FEE_CHECK_INFO_MIDDLE_JOB", "账单补偿Job"),
    FINAL_STATEMENT_INFO_JOB("FINAL_STATEMENT_INFO_JOB", "结算单生成Job"),
    BADGE_TASK_TRY_RUNNING_JOB("BADGE_TASK_TRY_RUNNING_JOB", "徽章试跑Job")
    ;

    private final String code;
    private final String desc;

    JobType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}
