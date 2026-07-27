package cn.caijiajia.aresplus.dto.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AIStopCallRequest {
    private String sourceCode;
    private String caseNumber;
}