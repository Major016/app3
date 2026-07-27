package cn.caijiajia.aresjob.job.context;

import cn.caijiajia.aresjob.config.DpOssConfig;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * CollectionAchieveContext
 *
 * @author qiumingli3368
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CollectionAchieveContext extends JobContext {
    private static final long serialVersionUID = 6465168306936799667L;
    /**
     * 起始时间 yyyy-mm-dd HH:mm:ss
     */
    private String startTimeStr;
    /**
     * 结束时间 yyyy-mm-dd HH:mm:ss
     */
    private String endTimeStr;

    private Date startTime;

    private Date endTime;
}
