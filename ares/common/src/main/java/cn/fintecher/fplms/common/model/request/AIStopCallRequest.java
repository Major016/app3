package cn.fintecher.fplms.common.model.request;

import lombok.Data;

@Data
public class AIStopCallRequest {
    private String sourceCode;
    private String caseNumber;
}
