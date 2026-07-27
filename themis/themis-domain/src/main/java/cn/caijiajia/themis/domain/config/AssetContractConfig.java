package cn.caijiajia.themis.domain.config;

import lombok.Data;

/**
 * AssetContractConfig
 *
 * @author shijianpeng
 */
@Data
public class AssetContractConfig {
    // 债转模板号
    private String debtTemplateMain = "ZQZRXY-ZC";
    private String debtTemplateSub = "ZZXYFJ";
    // 债转批量大小
    private int debtBatchSize = 1;

    // 回执模板号
    private String smsReceiptTemplate = "ZZDXHZ";
    // 回执批量大小
    private int smsReceiptBatchSize = 1;
}
