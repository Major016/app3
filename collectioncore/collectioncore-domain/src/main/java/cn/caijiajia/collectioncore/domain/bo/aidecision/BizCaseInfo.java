package cn.caijiajia.collectioncore.domain.bo.aidecision;

import lombok.Data;

import java.io.Serializable;

/**
 * 从 DataPhin OSS 解析的案件信息 DTO
 * <p>
 * 对应 DataPhin 案件表 ads_app_collect_ai_decision_case_info_df 的 23 列，
 * 解析后用于写入 biz_case 表。
 * </p>
 *
 * @author dengyuanshuai
 * @date 2026/05/19
 */
@Data
public class BizCaseInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 跑数时间
     */
    private String rcdTim;

    /**
     * 用户唯一 ID
     */
    private String uid;

    /**
     * 案件号（customer_no）
     */
    private String customerNo;

    /**
     * 客户姓名
     */
    private String customerName;

    /**
     * 民族
     */
    private String customerNation;

    /**
     * 学历
     */
    private String educationDegree;

    /**
     * 客户城市
     */
    private String customerCity;

    /**
     * 总授信额度（分）
     */
    private String totalLimit;

    /**
     * 总未还金额（分）
     */
    private String totalUnpaidAmount;

    /**
     * 总逾期金额（分）
     */
    private String totalOverdueAmount;

    /**
     * 总未还本金（分）
     */
    private String totalUnpaidPrincipal;

    /**
     * 总逾期本金（分）
     */
    private String totalOverduePrincipal;

    /**
     * 当期应还总金额（分）
     */
    private String currentScheduleTotalAmount;

    /**
     * 额度使用率
     */
    private String limitRate;

    /**
     * 历史最大逾期金额（分）
     */
    private String historyMaxOverdueAmount;

    /**
     * 历史最大逾期天数
     */
    private String historyMaxOverdueDays;

    /**
     * 逾期状态（如 M7+）
     */
    private String overdueStatus;

    /**
     * 逾期天数
     */
    private String overdueDays;

    /**
     * 到期日
     */
    private String dueDate;

    /**
     * 最近还款时间
     */
    private String lastRepaymentTime;

    /**
     * 催收全部次数
     */
    private String collectionAllCount;

    /**
     * 催收 M2 次数
     */
    private String collectionM2Count;
}
