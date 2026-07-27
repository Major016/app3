package cn.caijiajia.collectionengine.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author xiongzixuan.
 * @date 2021/4/27.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MigrateDateContext {

    /**
     * 批次号
     */
    private String batchNo;
    /**
     * 分页大小
     */
    private Integer pageSize;

    /**
     * 当天日期
     */
    private Date currentDate;

    /**
     * 分案结果跑批总数
     */
    private int caseResultBatchSum;

    /**
     * 联系人跑批总数
     */
    private int contactInfoBatchSum;

    /**
     * 客户信息跑批总数
     */
    private int custInfoBatchSum;

    /**
     * 订单信息跑批总数
     */
    private int orderInfoBatchSum;

    /**
     * 出催信息跑批总数
     */
    private int outInfoBatchSum;
}
