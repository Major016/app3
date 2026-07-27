package cn.caijiajia.aresplus.dto.req.loancore;

import lombok.Data;

import java.util.List;

@Data
public class LoanBillRequest {

    private String range = "T";

    private List<String> billNos;

    private List<String> statuses;

    private String uid;

}
