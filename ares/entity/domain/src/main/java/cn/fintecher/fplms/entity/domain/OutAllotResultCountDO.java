package cn.fintecher.fplms.entity.domain;

import lombok.Data;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: OutAllotResultCountDO
 *
 * @author: feiyang.duan
 * @date: 2022/9/26 5:01 PM
 * @description: 自动委外结果统计
 */
@Data
public class OutAllotResultCountDO {
    private String ruleCode;
    private Integer count;
}
