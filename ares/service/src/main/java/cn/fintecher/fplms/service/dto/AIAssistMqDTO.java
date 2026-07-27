package cn.fintecher.fplms.service.dto;

import lombok.*;

import java.util.Date;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AIAssistMqDTO {
    private String caseNumber;

    private String agentId;

    private String msgType;

    private Long uid;

    private String msg;

    private String status;

}
