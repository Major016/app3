package cn.caijiajia.collectionengine.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2022/5/23
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommonDecisionContext {
    /**
     * 分片总数
     */
    private Integer shardingTotal;

    /**
     * 分片项
     */
    private Integer shardingItem;

    /**
     * 分页数
     */
    private Integer pageSize;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 当前日期，时间为yyyyMMdd
     */
    private Date currentDate;


    /**
     * 处理总数
     */
    private Integer batchSum;

    /**
     * job类型
     */
    private String jobType;

    /**
     * 案件失败标志
     * 如果为true代表案件有异常
     */
    private boolean caseFailed = false;


    /**
     * 成功数
     */
    private AtomicLong successTotal;

    /**
     * BizKey
     */
    private String bizKey;

    // 配置参数
    /**
     * 限流的重试间隔
     */
    private Integer rateLimitRetryInterval;

}
