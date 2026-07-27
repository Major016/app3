package cn.caijiajia.collectioncore.domain.bo.aiaction;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 小脑on_event 接口，扣款动作回调参数详情
 *
 * @author yaosongbing
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ManualDeductDetail {

    /**
     * 失败原因
     */
    private String  failReason;

    /**
     * 扣款日期
     */
    private String deductDate;


    /**
     * 扣款金额
     */
    private BigDecimal deductAmount;


    /**
     * 扣款状态
     */
    private String deductStatus;

}
