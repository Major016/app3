package cn.caijiajia.collectionmeasure.application.job.context;

import cn.caijiajia.collectionmeasure.domain.enums.JobType;
import cn.caijiajia.collectionmeasure.domain.enums.RedisLockKey;
import lombok.Data;

import java.io.Serializable;

/**
 * JobContext
 *
 * @author shijianpeng
 */
@Data
public class JobContext implements Serializable {
    private static final long serialVersionUID = -5985485954402859508L;
    /**
     * jobType
     */
    private JobType jobType;
    /**
     * redisLockKey
     */
    private RedisLockKey redisLockKey;
    /**
     * 批次号
     */
    private String batchNo;
    /**
     * 分片总数
     */
    private Integer shardingTotal;
    /**
     * 当前分片号
     */
    private Integer shardingItem;
    /**
     * 是否是手动执行
     */
    private Boolean isExecuteByManual;
    /**
     * 当前分片处理数据的数量
     */
    private Integer currentShardingDataNum = 0;
    /**
     * 当前分片处理数据成功数量
     */
    private Integer successDataNum = 0;
    /**
     * 当前分片处理数据失败数量
     */
    private Integer failedDataNum = 0;

    /**
     * 账单生成编号
     */
    private String checkBatchNo;

    /**
     * 临时字段
     */
    private String temporaryField;
}
