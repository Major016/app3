package cn.caijiajia.collectionengine.dto;

import cn.caijiajia.loan.intergration.resp.TNQBillResp;
import lombok.Data;

/**
 * term扩展
 */
@Data
public class LoanTermResponse extends TNQBillResp.Loan.Term{
    private Long dateTime;
}
