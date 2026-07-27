package cn.caijiajia.collectioncore.job;

import lombok.Data;

import java.util.Date;

/**
 * @author gufeng
 * @version 1.0
 * @date 2021/9/23 22:21
 */
@Data
public class AoChuangRecordFileDownLoadJobContext {

    private Date beginTime;

    private Date endTime;

    private Integer limit;

    private String tenant;

}
