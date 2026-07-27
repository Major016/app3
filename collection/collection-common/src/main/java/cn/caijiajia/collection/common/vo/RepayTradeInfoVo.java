package cn.caijiajia.collection.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayTradeInfoVo {
    private String repayApplyNo; // 交易日志编号
    private String repayAmount; // 金额
    private String repaySuccessAmount; // 成功金额
    private Long repaidTime; // 用户还款时间
    private Long repayCompletionTime; // 还款完成时间
    private String repayStatus; // 交易结果
    private String repayType; // 还款方式
}
