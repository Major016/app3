package cn.caijiajia.aresjob.job.context;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * AiAutoSummaryContext
 *
 * @author qiumingli3368
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AiAutoSummaryContext extends JobContext {
    private static final long serialVersionUID = 6465168306936399667L;

    private Date startTime;

    private Date endTime;

    /**
     * 起始时间 yyyy-mm-dd HH:mm:ss
     */
    private String startTimeStr;
    /**
     * 结束时间 yyyy-mm-dd HH:mm:ss
     */
    private String endTimeStr;

    private List<String> callIdList;

    //起始位置为当前时间 - startPosition （单位分钟）
    private Integer startPosition;

    //起始位置为当前时间 - endPosition （单位分钟）
    private Integer endPosition;

    //是否是手动
    private Boolean manual;
}
