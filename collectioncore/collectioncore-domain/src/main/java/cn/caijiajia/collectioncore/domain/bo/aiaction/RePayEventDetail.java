package cn.caijiajia.collectioncore.domain.bo.aiaction;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 还款事件详情
 *
 * @author yaosongbing
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RePayEventDetail {

    /**
     * 失败原因
     */
    private String failReason;


    /**
     * 还款时间
     */
    private String repayDateTime;


    /**
     * 还款方式
     */
    private String repayWay;


    /**
     * 还款金额
     */
    private Long repayAmount;


    /**
     * 还款状态
     */
    private String repayStatus;
}
