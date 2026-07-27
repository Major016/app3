package cn.caijiajia.themis.domain.config;

import lombok.Data;

import java.io.Serializable;

/**
 * AssetBatchSoldBpmConfig
 *
 * @author shijianpeng
 */
@Data
public class AssetBatchSoldBpmConfig implements Serializable {
    private static final long serialVersionUID = 3090386869685866012L;
    /**
     * bpmProcessKey
     */
    private String bpmProcessKey;
    /**
     * 任务标题组合格式
     */
    private String issue;
    /**
     * 任务描述
     */
    private String description;
    /**
     * 任务简要说明
     */
    private String summary;

    /**
     * defaultConfig
     *
     * @return SupplementEvidenceConfig
     */
    public static AssetBatchSoldBpmConfig defaultConfig() {
        AssetBatchSoldBpmConfig config = new AssetBatchSoldBpmConfig();
        config.setBpmProcessKey("themis_batch_sold");
        config.setIssue("资产处置出让审批");
        config.setDescription("资产处置出让审批-任务描述");
        config.setSummary("资产处置出让审批-任务简要说明");
        return config;
    }
}

