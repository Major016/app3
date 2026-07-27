package cn.caijiajia.collectioncore.domain.config.aidecision;

import lombok.Data;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * DataPhin OSS 配置类
 * <p>
 * 参考 themis DpOssConfig 模式，配置 OSS 账号、桶名、路径前缀、分区键等。
 * 包含案件数据表和推送完成标识表的 DpTableConfig。
 * </p>
 *
 * @author dengyuanshuai
 * @date 2026/05/19
 */
@Data
public class DpOssConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * OSS 账号（Vault 多账号标识，如 "bigdata"）
     */
    private String account;

    /**
     * OSS 桶名
     */
    private String bucketName;

    /**
     * OSS 路径前缀（不含桶名，如 dp_ads_app_collect.db/ads_app_collect_ai_decision_case_info_df）
     */
    private String pathPrefix;

    /**
     * 分区键（默认 "ds"）
     */
    private String partitionKey;

    /**
     * 空值标记列表（DataPhin 导出文件中 \N 表示 null）
     */
    private List<String> emptyValue;

    /**
     * 案件数据表配置
     */
    private DpTableConfig caseInfoTable;

    /**
     * 推送完成标识表（flag 表）配置
     */
    private DpTableConfig pushResultTable;

    /**
     * 创建默认配置
     */
    public static DpOssConfig defaultConfig() {
        DpOssConfig config = new DpOssConfig();
        config.setPartitionKey("ds");
        config.setEmptyValue(Collections.singletonList("\\N"));
        return config;
    }

    /**
     * DataPhin 表配置
     */
    @Data
    public static class DpTableConfig implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * DataPhin 表名（如 ads_app_collect_ai_decision_case_info_df）
         */
        private String tableName;

        /**
         * 列数（用于校验 CSV 行的列数是否匹配）
         */
        private Integer columnNum;

        /**
         * 列映射配置列表
         */
        private List<DpTableColumnConfig> columnConfigs;
    }

    /**
     * DataPhin 表列映射配置
     */
    @Data
    public static class DpTableColumnConfig implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * CSV 列索引（0-based）
         */
        private Integer index;

        /**
         * DataPhin 原始列名
         */
        private String columnName;

        /**
         * Java 字段名（映射到 BO 属性）
         */
        private String fieldName;

        /**
         * 列说明
         */
        private String comment;

        /**
         * 默认值（当单元格为空或 \N 时使用）
         */
        private String defaultValue;

        /**
         * 是否参与 UPDATE 操作
         */
        private Boolean updateFlag = Boolean.FALSE;
    }
}
