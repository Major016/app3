package cn.caijiajia.collection.common.resp.olei;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CustomerInfoResp {

    private String debtSum; // 当前逾期金额

    private String totalLoanAmount; // 逾期+未来金额

    private String uid;

    private String custName; // 客户姓名

    private String custNo; // 客户号

    private String fee; // 手续费

    private String warrantyFee; // 担保费

    private String lateFee; // 违约金

    private String interest; // 罚息
}
