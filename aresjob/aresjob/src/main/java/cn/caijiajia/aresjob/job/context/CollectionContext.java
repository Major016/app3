package cn.caijiajia.aresjob.job.context;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 入参链路job通用上下文
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CollectionContext extends JobContext {
    /**
     * AI分案 间隔开始时间
     */
    private Date startDate;

    /**
     * AI分案 间隔结束时间
     */
    private Date endDate;

}
