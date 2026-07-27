package cn.caijiajia.aresplus.domain.vo.aiassist;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AiAssistCaseInfoVo {
    private String uid;

    private String caseNumber;


    private String customerName;


    private BigDecimal totalOverdueAmount;

    private Long overdueDays;
}
