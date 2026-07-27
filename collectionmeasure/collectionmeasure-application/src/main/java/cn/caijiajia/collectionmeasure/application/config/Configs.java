package cn.caijiajia.collectionmeasure.application.config;

import cn.caijiajia.collectionmeasure.application.bo.BpmProcessKeyBo;
import cn.caijiajia.collectionmeasure.application.job.perform.config.*;
import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import lombok.Getter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Configs
 *
 * @author shijianpeng
 */
@AppConf
@Getter
public class Configs {
    /**
     * DP配置
     */
    @ConfElement(name = "collectionmeasure_dp_config")
    private final DpOssConfigDTO dpOssConfigDTO = DpOssConfigDTO.defaultConfig();
    /**
     * Job配置
     */
    @ConfElement(name = "collectionmeasure_job_config")
    private final JobConfigDTO jobConfigDTO = JobConfigDTO.defaultConfig();
    /**
     * 邮件配置
     */
    @ConfElement(name = "collectionmeasure_email_config")
    private final EmailConfigDTO emailConfigDTO = EmailConfigDTO.defaultConfig();
    /**
     * 数据库批量操作数量
     */
    @ConfElement(name = "collectionmeasure_db_batch_size")
    private  int dbBatchSize = 500;
    /**
     * 奖惩导入最大条数
     */
    @ConfElement(name = "collectionmeasure_behavior_import_max_count")
    private int behaviorImportMaxCount = 2000;

    /**
     * 奖惩上传单次最大insert条数
     */
    @ConfElement(name = "collectionmeasure_batch_count")
    private int batchCount = 500;

    /**
     * 奖惩上传单次最大insert条数
     */
    @ConfElement(name = "collectionmeasure_behavior_remark_length")
    private int behaviorRemarkLength = 500;

    /**
     * bpm流程key信息
     */
    @ConfElement(name = "collectionmeasure_processkey")
    private BpmProcessKeyBo processKeyBo;


    @ConfElement(name = "collectionmeasure_pageSize")
    private Integer pageSize=50;

    @ConfElement(name = "collectionmeasure_cursorSize")
    private Integer cursorSize=3;

    /**
     * 单价导入最大条数
     */
    @ConfElement(name = "collectionmeasure_fee_price_import_max_count")
    private int feePriceImportMaxCount = 1000;

    /**
     * 账单补偿最大条数
     */
    @ConfElement(name = "collectionmeasure_middle_max_count")
    private int feeCheckInfoMiddleCount = 500;

    /**
     * 账单补偿最大条数
     */
    @ConfElement(name = "collectionmeasure_dp_file_conf")
    private List<String> dpFileConf;

    /**
     * 差异率高亮阈值
     */
    @ConfElement(name = "collectionmeasure_highLight_config")
    private int highLightConfig = 5;

    /**
     * oss一次性取最大文件数
     */
    @ConfElement(name = "collectionmeasure_oss_maxKeys")
    private Integer collectionmeasureOssMaxKeys = 500;

    /**
     * 身份管理平台数据资源配置
     */
    @ConfElement(name = "collectioncore_auth_data_source_conf")
    private Map<String, AuthDataSourceConfigDTO> authDataSourceMap;

    /**
     * 租户信息配置
     */
    @ConfElement(name = "collectioncore_tenant_info_conf")
    private Map<String, TenantInfoConfigDTO> tenantInfoConfigMap;

    /**
     * 贷后徽章计划编码
     */
    @ConfElement(name = "collectionmeasure_plan_scene_badge")
    private Map<String, List<String>> badgePlanScene = new HashMap<>();

    /**
     * 贷后徽章过期job日数配置
     */
    @ConfElement(name = "collectionmeasure_badge_expire_job_expire_days")
    private Integer badgeExpireJobExpireDays = 7;

    /**
     * 贷后徽章过期job Batch size配置
     */
    @ConfElement(name = "collectionmeasure_badge_expire_job_batch_size")
    private Integer badgeExpireJobBatchSize = 500;

    /**
     * 身份管理平台数据资源配置 collectionmeasure
     */
    @ConfElement(name = "collectionmeasure_auth_data_source_conf")
    private Map<String, AuthDataSourceConfigDTO> collectionmeasureAuthDataSourceMap;

    /**
     * 惩罚类型配置
     */
    @ConfElement(name = "collectionmeasure_tenantCode_jlkfcllx")
    private Map<String, String> collectionmeasureTenantJlkfcllxMap = new HashMap<String, String>() {
        {
        put("postLoan", "jlkfcllx");
        put("electricPin", "jlkfcllx_electricPin");
        }
    };

    /**
     * 作业标签
     */
    @ConfElement(name = "collectionmeasure_tenantCode_jb")
    private Map<String, String> collectionmeasureTenantJbMap = new HashMap<String, String>() {
        {
        put("postLoan", "jlb");
        put("electricPin", "jlb_electricPin");
        }
    };
}
