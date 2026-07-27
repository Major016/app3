package cn.fintecher.fplms.common.model.response;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
public class LoanTermResponse {
    private String termId;
    private String termStatus;
    private String exceedStatus;
    private BigDecimal overDueAmt;
    private List<LoanBnpResponse> bnpList;
    private Date pmtDueDate;
    private Long dateTime;
}
