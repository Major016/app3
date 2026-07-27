package cn.caijiajia.collectioncore.common.req.aidecision;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 大脑初始化 Job 手动执行请求
 *
 * @author claude
 * @date 2026/05/22
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BrainInitJobExecuteRequest {

    /**
     * SchedulerPlus 分片上下文
     */
    private ShardingContextReq shardingContext;

    /**
     * Job 外部入参
     */
    private String externalData;

    /**
     * SchedulerPlus 分片上下文请求
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class ShardingContextReq {

        /**
         * 当前分片编号
         */
        private Integer shardingItem;

        /**
         * 总分片数
         */
        private Integer shardingTotal;

        /**
         * 是否补偿执行
         */
        private Boolean compensationFlag;

        /**
         * 分片 ID
         */
        private String shardingId;
    }
}
