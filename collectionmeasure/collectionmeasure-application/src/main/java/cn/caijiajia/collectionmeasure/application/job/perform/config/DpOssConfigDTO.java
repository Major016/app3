package cn.caijiajia.collectionmeasure.application.job.perform.config;

import lombok.Data;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * DpOssConfigDTO
 *
 * @author shijianpeng
 */
@Data
public class DpOssConfigDTO implements Serializable {
    private static final long serialVersionUID = -1222239346977639398L;
    /**
     * 账户
     */
    private String account;
    /**
     * 桶名
     */
    private String bucketName;
    /**
     * pathPrefix
     */
    private String pathPrefix;
    /**
     * 分区字段Key
     */
    private String partitionKey;
    /**
     * 空值标识，用于配置Dp中空值，方便应用过滤空值；通常DP只有“\N”表示空值
     */
    private List<String> emptyValue;
    /**
     * ads_app_collect_day_performance_push_result_df
     */
    private DpTableConfig performancePushResultDf;
    /**
     * ads_app_collect_day_performance_data_df
     */
    private DpTableConfig performanceReportDf;
    /**
     * 绩效指标中心
     */
    private DpTableConfig performanceDataDf;
    /**
     * ads_app_collect_day_performance_queue_target_df
     */
    private DpTableConfig performanceQueueTargetDf;

    /**
     * ads_app_collect_fee_detail_di
     */
    private DpTableConfig checkInfoImportDf;
    /**
     * ads_app_collect_fee_push_result_df
     */
    private DpTableConfig checkInfoImportResultDf;

    /**
     * default
     *
     * @return DpOssConfigDTO
     */
    public static DpOssConfigDTO defaultConfig() {
        DpOssConfigDTO dpOssConfigDTO = new DpOssConfigDTO();
        // Test env
        dpOssConfigDTO.setAccount("bigData");
        dpOssConfigDTO.setBucketName("lattebank-bigdata-dp-ads-app-collect-sit");
        dpOssConfigDTO.setPathPrefix("dp_ads_app_collect_sit.db");
        // All env
        dpOssConfigDTO.setPartitionKey("ds");
        dpOssConfigDTO.setEmptyValue(Collections.singletonList("\\N"));
        dpOssConfigDTO.setPerformancePushResultDf(new DpTableConfig("ads_app_collect_day_performance_push_result_df", 4));
        dpOssConfigDTO.setPerformanceReportDf(new DpTableConfig("ads_app_collect_day_performance_report_df", 69));
        dpOssConfigDTO.setPerformanceDataDf(new DpTableConfig("ads_app_collect_day_performance_data_df", 8));
        dpOssConfigDTO.setPerformanceQueueTargetDf(new DpTableConfig("ads_app_collect_day_performance_queue_target_df", 5));
        dpOssConfigDTO.setCheckInfoImportDf(new DpTableConfig("ads_app_collect_fee_detail_di", 5));
        return dpOssConfigDTO;
    }

    /**
     * Dp表配置
     */
    @Data
    public static class DpTableConfig implements Serializable {
        private static final long serialVersionUID = -598742065050071774L;
        /**
         * 表名
         */
        private String tableName;
        /**
         * 列个数
         */
        private Integer columnNum;
        /**
         * 列配置
         */
        private List<DpTableColumnConfig> dpTableColumnConfigs;

        public DpTableConfig() {
        }

        public DpTableConfig(String tableName, Integer columnNum) {
            this.tableName = tableName;
            this.columnNum = columnNum;
        }
    }

    /**
     * Dp表字段配置
     */
    @Data
    public static class DpTableColumnConfig implements Serializable {
        private static final long serialVersionUID = -2070887831651604577L;
        /**
         * index
         */
        private Integer index;
        /**
         * 列名
         */
        private String name;
        /**
         * 备注
         */
        private String comment;
        /**
         * 数据类型
         */
        private String dataType;
        /**
         * 默认值
         */
        private String defaultValue;
        /**
         * 是否需要自动创建:
         * 1、目前用于指标是否自动创建
         */
        private Boolean isNeedAutoCreate;
    }
}
