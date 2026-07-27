package cn.fintecher.fplms.service.model.response;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/10/25 19:46
 */
@Data
public class UserMonitorResponse implements Serializable {

    private static final long serialVersionUID = 1443148334499807337L;
    /*
     *催收员id
     */
    private Long collectorId;

    /*
     *组织机构id
     */
    private Long deptId;

    /*
     *组织机构
     */
    private String deptName;
    /*
     *职场
     */
    private String jobMarket;
    /*
     *催收员姓名
     */
    private String realName;
    /*
     *新进案件数
     */
    private Long newCaseCount;
    /*
     *新进案件金额
     */
    private BigDecimal newCaseAmount;
    /*
     *在催案件数
     */
    private Long inCollectionCount;
    /*
     *在催案件金额
     */
    private BigDecimal inCollectionAmount;
    /*
     *在催案件当日处理量
     */
    private Long inCollectionDealCount;
    /*
     *新进案件当日处理量
     */
    private Long newCaseTodayDealCount;
    /*
     *在催案件当日承诺还款案件数
     */
    private Long inCollectionPtpCount;
    /*
     *存量案件处理量
     */
    private Long oldCaseAllDealCount;
    /*
     *在催案件当日有效案件处理量
     */
    private Long inCollectionEffectiveDealCount;
    /*
     *当日已处理案件占比
     */
    private Object  dealPercent;
    /*
     *当日有效联络客户占比
     */
    private Object effectivePercent;
    /*
     *进件案件均件金额=进件案件逾期金额/新进案件数
     */
    private BigDecimal  newCaseAve;
    /*
     *当在催案件均金额=在催案件金额/在催案件数
     */
    private BigDecimal inCollectionAve;

    private String message;

}
