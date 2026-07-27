package cn.caijiajia.aresplus.dto.resp.loancore;

import lombok.Data;

import java.util.List;

@Data
public class LoanBillResponse {
    private Integer loanCount;
    private List<LoanBillInfoResponse> loanList;
}
