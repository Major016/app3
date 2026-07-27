package cn.caijiajia.themis.domain.config;

import lombok.Data;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * DpOssConfig
 *
 * @author shijianpeng
 */
@Data
public class DpOssConfig implements Serializable {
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
    // 各种Dp表
    /**
     * ads_app_collect_law_case_info_month_di
     */
    private DpTableConfig lawCaseInfoMonthDi;
    /**
     * ads_app_collect_law_repay_info_month_di
     */
    private DpTableConfig lawRepayInfoMonthDi;
    /**
     * ads_app_collect_law_evidence_month_di
     */
    private DpTableConfig lawEvidenceMonthDi;
    /**
     * ads_app_collect_asset_case_info_month_di
     */
    private DpTableConfig assetCaseInfoMonthDi;
    /**
     * ads_app_collect_asset_repay_info_month_di
     */
    private DpTableConfig assetRepayInfoMonthDi;
    /**
     * ads_app_collect_asset_evidence_month_di
     */
    private DpTableConfig assetEvidenceMonthDi;
    /**
     * ads_app_collect_law_push_result_df
     */
    private DpTableConfig lawPushResultDf;

    /**
     * default
     *
     * @return DpOssConfig
     */
    public static DpOssConfig defaultConfig() {
        DpOssConfig dpOssConfig = new DpOssConfig();
        dpOssConfig.setPartitionKey("ds");
        dpOssConfig.setEmptyValue(Collections.singletonList("\\N"));
        return dpOssConfig;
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
        private String columnName;
        /**
         * Class的字段名称
         */
        private String fieldName;
        /**
         * 备注
         */
        private String comment;
        /**
         * 默认值
         */
        private String defaultValue;
        /**
         * 是否支持更新
         */
        private Boolean updateFlag = Boolean.FALSE;
    }
}
