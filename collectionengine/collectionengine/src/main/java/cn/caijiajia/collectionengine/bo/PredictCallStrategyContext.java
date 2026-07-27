package cn.caijiajia.collectionengine.bo;

import cn.caijiajia.collectioncore.common.vo.PredictCallStrategyVo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PredictCallStrategyContext {

    /**
     * 策略code
     */
    private String strategyCode;

    /**
     * 当前日期
     */
    private Date currentDate;

    /**
     * job类型
     */
    private String jobType;

    /**
     * 分页数
     */
    private Integer pageSize;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 跑批总数
     */
    private AtomicLong batchTotal;

    /**
     * 跑批成功数
     */
    private AtomicLong totalSuccess;





}
