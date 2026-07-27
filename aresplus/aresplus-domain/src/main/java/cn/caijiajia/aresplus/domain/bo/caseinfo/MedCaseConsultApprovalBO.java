package cn.caijiajia.aresplus.domain.bo.caseinfo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 调解协商还款审批-数据
 *
 * @author shijianpeng
 */
@Data
public class MedCaseConsultApprovalBO {
    // 页面展示用
    /**
     * 调解案号
     */
    private String medNo;
    /**
     * 渠道客户唯一标识
     */
    private String channelCustNo;
    /**
     * 申请人姓名
     */
    private String applyName;
    /**
     * 被申请人姓名
     */
    private String respondentName;
    /**
     * 调解立案日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date medFilingDate;
    /**
     * 调解截止日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date medExpiryDate;
    /**
     * 调解留案日期-描述
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date medLeaveDateDesc;
    /**
     * 协商还款金额，单位元
     */
    private String consultAmt;
    /**
     * 减免金额，单位元
     */
    private String exemptionAmt;
    /**
     * 协商还款金额占本金比例
     */
    private String consultAmtProportion;
    /**
     * 协商日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date consultDate;
    /**
     * 协商期数
     */
    private Integer consultPeriods;
    /**
     * 说明
     */
    private String description;
    /**
     * 还款计划
     */
    private List<StageInfo> stageInfos;
    // 服务交互用
    /**
     * 协商还款编号
     */
    private String negotiateNo;
    /**
     * 是否存在自动留案情况:Y-是，N-否
     */
    private String autoLeaveCase;
    /**
     * 调解留案日期，时分秒为23:59:59
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date medLeaveDate;

    /**
     * 还款计划
     */
    @Data
    public static class StageInfo {
        // 页面展示用
        /**
         * 期数
         */
        private Integer consultPeriods;
        /**
         * 协商应还日
         */
        @JsonFormat(pattern = "yyyy-MM-dd")
        private Date consultRepayDate;
        /**
         * 应还金额，单位元
         */
        private String consultAmt;
    }
}
