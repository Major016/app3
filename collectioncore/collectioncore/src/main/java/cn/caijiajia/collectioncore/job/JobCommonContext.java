package cn.caijiajia.collectioncore.job;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/26 16:28
 */
@Data
public class JobCommonContext {

    private Date beginTime;

    private Date endTime;

    private Integer limit;

    private List<String> bizSerials;

}
