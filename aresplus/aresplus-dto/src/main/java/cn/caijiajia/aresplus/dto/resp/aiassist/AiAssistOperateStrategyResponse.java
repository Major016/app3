package cn.caijiajia.aresplus.dto.resp.aiassist;

import lombok.Data;

@Data
public class AiAssistOperateStrategyResponse {

    private String uid;

    private String caseNumber;


    private String customerName;


    private String totalOverdueAmount;

    private Long overdueDays;

    private String status;

}
