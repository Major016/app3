package cn.caijiajia.collection.context;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2022/7/21 10:31
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExtendDataPush2AresContext {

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
     * 扩展字段推送批次号
     */
    private String aresBatchNo;

    /**
     * 扩展字段推送key
     */
    private String extendKey;

    /**
     * 当前日期，时间为yyyyMMdd
     */
    private Date currentDate;

    /**
     * 扩展数据推送至指望系统应跑总数
     */
    private Integer caseCount;

    /**
     * 扩展数据推送至指望系统失败总数
     */
    private Integer caseFailCount;


}
