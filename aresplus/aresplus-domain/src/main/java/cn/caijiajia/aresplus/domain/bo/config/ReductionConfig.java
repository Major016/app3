package cn.caijiajia.aresplus.domain.bo.config;

import lombok.Data;

import java.util.Set;

@Data
public class ReductionConfig {
    // 协议配置
    /**
     * 协议场景
     */
    private String contractSceneCode;
    /**
     * 协议子场景
     */
    private String contractScenePeriod;
    /**
     * 赋强公证程序文件
     */
    private String notaryContractCode;

    /**
     * 赋强公证承诺书
     */
    private String notaryPromiseContractCode;
    // 短信配置
    /**
     * 发送减免签署协议短信-trigger
     */
    private String contractSignSmsTrigger;
    /**
     * 发送减免成功短信-trigger
     */
    private String sucSmsTrigger;
    /**
     * 发送减免失效短信-trigger
     */
    private String overdueSmsTrigger;
    /**
     * 协议签署Url
     */
    private String contractSignUrl;
    /**
     * 协议签署Url-回收时间
     */
    private Integer contractSignRecycleTime;
    /**
     * 允许上传的文件类型
     */
    private Set<String> allowFileTypeSet;

    /**
     * defaultConfig
     *
     * @return ReductionConfig
     */
    public static ReductionConfig defaultConfig() {
        ReductionConfig config = new ReductionConfig();
        // 协议场景配置
        config.setContractSceneCode("COLLECT_STEP");
        config.setContractScenePeriod("FQGZ_REDUCTION");
        // 协议Code
        config.setNotaryContractCode("FQGZCXWJ");
        config.setNotaryPromiseContractCode("FQGZCNS");
        // 协议签署短信
        config.setContractSignSmsTrigger("reduction_contract_sign");
        config.setSucSmsTrigger("reduction_suc");
        config.setOverdueSmsTrigger("reduction_overdue");
        config.setContractSignUrl("https://c.sit.lattebank.com/businessweb/repayment-negotiateConfirm?negotiateNo=");
        config.setContractSignRecycleTime(60 * 60 * 24 * 365);
        return config;
    }

}
