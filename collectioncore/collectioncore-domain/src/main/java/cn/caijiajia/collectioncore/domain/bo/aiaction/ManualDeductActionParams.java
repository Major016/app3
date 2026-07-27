package cn.caijiajia.collectioncore.domain.bo.aiaction;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * AI决策人工扣款动作参数
 *
 * @author yaosongbing
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ManualDeductActionParams {

    /**
     * 规则码
     */
    private String ruleCode;


    /**
     * 逾期金额
     */
    @JSONField(name = "overdue_amount")
    private BigDecimal overdueAmount;

    /**
     * 扣款金额
     */
    private BigDecimal amount;
}
