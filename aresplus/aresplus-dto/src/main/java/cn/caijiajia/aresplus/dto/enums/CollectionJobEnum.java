package cn.caijiajia.aresplus.dto.enums;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: CollectionJobEnum
 *
 * @author: feiyang.duan
 * @date: 2022/11/4 3:58 PM
 * @description: 入催链路job枚举
 */
public enum CollectionJobEnum {

    /**
     * 水平越权job
     */
    TENANT_CASE_AUTH_JOB,

    /**
     * 自动委外
     */
    TENANT_AUTO_OUT_CASE_JOB,

    /**
     * 更新规则码job
     */
    TENANT_UPDATE_RULE_CODE_JOB,
    /**
     * ares分案job
     */
    TENANT_CASE_DISTRIBUTE_JOB,
    /**
     * 案件信息导入job
     */
    TENANT_CASE_INFO_JOB,
    /**
     * 订单信息导入job
     */
    TENANT_LONE_INFO_JOB,
    /**
     * 联系人信息导入job
     */
    TENANT_PERSONAL_CONTACT_INFO_JOB,
    /**
     * 分案结果导入job
     */
    TENANT_CASE_RESULT_INFO_JOB,
    /**
     * 出催job
     */
    TENANT_OUT_COLLECTION_JOB,
    /**
     * 批量换取uid任务
     */
    TENANT_BATCH_UPDATE_UID_JOB,
    /**
     * 日切job
     */
    DAY_CLEAR_JOB,
    /**
     * 扩展信息同步任务
     */
    TENANT_EXT_INFO_SYNC_JOB;
}
