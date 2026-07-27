package cn.fintecher.fplms.common.model.response;

import lombok.Data;

import java.util.List;

@Data
public class LoanBillResponse {
    private Integer loanCount;
    private List<LoanBillInfoResponse> loanList;
}
