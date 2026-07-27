package cn.caijiajia.collectionmeasure.domain.message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 绩效任务完成消息
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PerformanceTaskCompleteMsg {


    /**
     * 业务线编码
     */
    private String tenantCode;
    /**
     * 绩效方案编码
     */
    private String planCode;

    /**
     * 执行完成时间
     */
    private Date completeTime;

}