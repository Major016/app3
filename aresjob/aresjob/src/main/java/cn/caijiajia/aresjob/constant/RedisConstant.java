package cn.caijiajia.aresjob.constant;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: RedisConstant
 *
 * @author: feiyang.duan
 * @date: 2022/11/8 7:17 PM
 * @description: redis常量
 */
public interface RedisConstant {
    String REDIS_KEY_PREFIX = "aresjob:";
    /**
     * user:id:
     */
    String USER_ID_REDIS = "user:id:";
    /**
     * user:entity:
     */
    String USER_ENTITY_REDIS = "user:entity:";
    /**
     * user:token:
     */
    String USER_TOKEN_REDIS = "user:token:";
    /**
     * user:resource:
     */
    String USER_RESOURCE_REDIS = "user:resource:";
    /**
     * Ares登陆用户Set
     */
    String USER_LOGIN_SET = "ares:user:login:";

    /**
     * 调解案件导入
     */
    String MED_CASE_INFO_REDIS = "med:case:info:import";
    /**
     * 天津滨海短信文件生成
     */
    String TIAN_JIN_BIN_HAI_CASE_SMS = REDIS_KEY_PREFIX + "tianjinbinhai:";

    /**
     * 用户违规导入
     */
    String USER_VIOLATION_REDIS = "user:violation:";

    /**
     * 催收达成
     */
    String COLLECTION_ACHIEVE_REDIS = "collection:achieve:";

    /**
     * 联系方式导入计数
     */
    String REDIS_CONTACT_INFO_COUNT ="aresjob.contact.info.count";

    /**
     * 案件导入计数
     */
    String REDIS_CASE_INFO_COUNT ="aresjob.case.info.count";

    /**
     * 订单导入计数
     */
    String REDIS_ORDER_INFO_COUNT = "aresjob.order.info.count";
    /**
     * 租户协催分案落表
     */
    String TENANT_CASE_ASSIST_DISTRIBUTE_SAVE_RESULT = REDIS_KEY_PREFIX + "TENANT_CASE_ASSIST_DISTRIBUTE_SAVE_RESULT";

    /**
     * 实时AI摘要队列
     */
    String REALTIME_AI_SUMMARY_QUEUE = "aresjob:realtime_ai_summary_queue";

    /**
     * ai
     */
    String AI_SUMMARY_MQ = "ai:summary:mq";


    /**
     * ai
     */
    String AI_SCRIPT_REPAY_REDIS = "aresjob:ai:script:repay:key:";

}
