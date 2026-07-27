package cn.fintecher.fplms.service.model.response;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * Copyright (C), 2022, 数禾
 * FileName: RuleCodeAlgorithmResponse
 *
 * @author: feiyang.duan
 * @date: 2022/8/23 4:29 PM
 * @description: 规则码算法
 */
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
