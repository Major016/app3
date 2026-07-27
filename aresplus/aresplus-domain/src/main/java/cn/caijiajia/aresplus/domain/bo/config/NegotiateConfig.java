package cn.caijiajia.aresplus.domain.bo.config;

import lombok.Data;

import java.io.Serializable;

/**
 * 协商还款配置
 *
 * @author shijianpeng
 */
@Data
public class NegotiateConfig implements Serializable {
    private static final long serialVersionUID = 6892012099158748907L;
    // 特征
    /**
     * 特征key：赋强公证
     */
    private String negotiateFeatureKey;
    // 协议场景配置
    /**
     * 协议场景
     */
    private String contractSceneCode;
    /**
     * 协议子场景
     */
    private String contractScenePeriod;
    // 协议Code
    /**
     * 债务分期服务合同
     * （ZWFQFWHT）
     */
    private String planContractCode;
    /**
     * 债务分期服务客户知情书
     * （ZWFQKHZQS）
     */
    private String customerNoticeContractCode;
    /**
     * 自动还款及委托扣款协议
     * （ZWFQKKXY）
     */
    private String autoDeductContractCode;
    // 协议签署短信
    /**
     * 协商还款协议签署短信-trigger
     */
    private String negotiateContractSignSmsTrigger;
    /**
     * 协商还款成功短信-trigger
     */
    private String negotiateConfirmSucSmsTrigger;
    /**
     * 协商还款失效短信-trigger
     */
    private String negotiateCancelSmsTrigger;
    /**
     * 协议签署Url
     */
    private String contractSignUrl;
    /**
     * 协议签署Url-回收时间
     */
    private Integer contractSignRecycleTime;
    // Bpm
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
    // AO接口交互
    /**
     * 协商还款申请取消批量条数
     */
    private Integer cancelBatchSize;

    /**
     * defaultConfig
     *
     * @return LoginConfig
     */
    public static NegotiateConfig defaultConfig() {
        NegotiateConfig config = new NegotiateConfig();
        // 特征
        config.setNegotiateFeatureKey("negotiate_repayment_notarty_key");
        // 协议场景配置
        config.setContractSceneCode("COLLECT_STEP");
        config.setContractScenePeriod("NEGOTIATE_REPAY");
        // 协议Code
        config.setPlanContractCode("ZWFQFWHT");
        config.setCustomerNoticeContractCode("ZWFQKHZQS");
        config.setAutoDeductContractCode("ZWFQKKXY");
        // 协议签署短信
        config.setNegotiateContractSignSmsTrigger("negotiate_contract_sign");
        config.setNegotiateConfirmSucSmsTrigger("negotiate_confirm_suc");
        config.setNegotiateCancelSmsTrigger("negotiate_cancel");
        config.setContractSignUrl("https://c.sit.lattebank.com/businessweb/repayment-negotiateConfirm?negotiateNo=");
        config.setContractSignRecycleTime(60 * 60 * 24 * 7);
        // bpm
        config.setBpmProcessKey("aresplus_negotiate_repayment_apply");
        config.setIssue("协商还款申请审批流程");
        config.setDescription("协商还款申请审批流程");
        config.setSummary("协商还款申请审批流程");
        // 协商还款申请取消批量条数
        config.setCancelBatchSize(200);
        return config;
    }

}
