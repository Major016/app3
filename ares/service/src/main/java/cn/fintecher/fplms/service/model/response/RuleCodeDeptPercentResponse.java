package cn.fintecher.fplms.service.model.response;

import lombok.Data;

import java.math.BigDecimal;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: RuleCodeDeptPercentResponse
 *
 * @author: feiyang.duan
 * @date: 2022/9/7 11:16 AM
 * @description: 规则码配置-机构占比
 */
@Data
public class RuleCodeDeptPercentResponse {
    private Long deptId;
    private BigDecimal percentValue;
    private BigDecimal totalProportion;
}
