package cn.fintecher.fplms.service.job.context;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2022/4/18 15:07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RuleCodeResourceContext {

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
     * 资源清空应跑总数
     */
    private Integer caseCount;

    /**
     * 资源清空失败总数
     */
    private Integer caseFailCount;

    /**
     * 资源清空规则码集合
     */
    private List<String> ruleCodes;
}
