package cn.fintecher.fplms.service.bo.allot;

import lombok.Data;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: DistributeParamBO
 *
 * @author: feiyang.duan
 * @date: 2022/12/14 2:28 PM
 * @description: 智能推荐规则码plc_rule_code表code_distribute_param字段bean
 */
@Data
public class RecommendDistributeParamBO {
    /**
     * 收藏上限
     */
    private Integer saveLimit;

    /**
     * 收藏天数
     */
    private Integer saveDays;

    /**
     * 推荐次数
     */
    private Integer recommendNum;
}
