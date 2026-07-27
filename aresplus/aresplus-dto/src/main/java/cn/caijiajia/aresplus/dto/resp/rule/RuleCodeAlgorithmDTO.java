package cn.caijiajia.aresplus.dto.resp.rule;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class RuleCodeAlgorithmDTO {
    private Long id;
    private String avoidType;
    private String amountType;
    private String resourceType;
    private Byte gapLimit;
    private BigDecimal balanceFactor;
    private List<Company> companyList;

    @Data
    public static class Company {
        private Long companyId;
        private String companyName;
        private String companyCode;
        private Long deptId;
        private String deptName;
        private BigDecimal percentValue;
    }
}
