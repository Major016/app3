package cn.caijiajia.collectionengine.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2022/12/15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendInitJobContext {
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
     * 成功数
     */
    private AtomicLong successTotal;

    /**
     * 规则码
     */
    private String ruleCode;

    /**
     * 剩余推荐次数
     */
    private Long recommendCountLeft;

    /**
     * 规则码下经办id
     */
    private List<Long> collectorIdList;
}
