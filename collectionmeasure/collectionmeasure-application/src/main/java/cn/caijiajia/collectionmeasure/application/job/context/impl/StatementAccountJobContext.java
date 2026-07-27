package cn.caijiajia.collectionmeasure.application.job.context.impl;

import cn.caijiajia.collectionmeasure.application.job.context.JobContext;
import cn.caijiajia.collectionmeasure.domain.enums.FrequencyEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 对账单计算上下文
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class StatementAccountJobContext extends JobContext {
    private static final long serialVersionUID = 3098073504725903070L;
    /**
     * 频率
     */
    private FrequencyEnum frequency;
    /**
     * 对账单批次
     */
    private String statementBatchNo;
    /**
     * 对账单周期开始时间
     */
    private Date cycleBeginTime;
    /**
     * 对账单周期结束时间
     */
    private Date cycleEndTime;
}
