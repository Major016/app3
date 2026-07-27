package cn.caijiajia.aresplus.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CaseStopMsg {
    /**
     * 客户号
     */
    private String caseNumber;
}
