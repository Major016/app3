package cn.caijiajia.aresjob.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CaseInfoRecordCountDTO {

    BigDecimal totalOverdueAmount;

    BigDecimal count;
}
