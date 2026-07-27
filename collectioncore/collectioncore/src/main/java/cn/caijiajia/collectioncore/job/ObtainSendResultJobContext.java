package cn.caijiajia.collectioncore.job;

import lombok.Data;

import java.util.Date;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/26 13:24
 */

@Data
public class ObtainSendResultJobContext {


    private Date beginTime;

    private Date endTime;

    private Integer limit;

}
