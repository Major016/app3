package cn.caijiajia.collectionengine.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/12/13 14:04
 */
@Data
public class AddEmptyTaskRequest {
    /*
     * 流程名称
     */
    private String flow_name;

    /*
     * 执行key
     */
    private String flow_key;

    /*
     * 流程版本
     */
    private Integer flow_version;

    /*
     * 客户范围
     */
    private String customer_area;

    /*
     * 客户范围
     */
    private List<String> uids;

    /*
     * 逾期天数开始
     */
    private Integer overDueDayBegin;

    /*
     * 逾期天数结束
     */
    private Integer overDueDayEnd;

    /*
     * 逾期金额开始
     */
    private BigDecimal overDueAmountBegin;

    /*
     * 逾期金额结束
     */
    private BigDecimal overDueAmountEnd;

    /*
     * 逾期阶段
     */
    private List<String> overDueStage;

    /*
     * 欠款总金额开始
     */
    private BigDecimal debtAmountBegin;

    /*
     * 欠款总金额结束
     */
    private BigDecimal debtAmountEnd;
}
