package cn.fintecher.fplms.service.model.response;

import lombok.Data;

import java.util.List;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: RecommendFeignCaseInfoVO
 *
 * @author: feiyang.duan
 * @date: 2022/12/7 5:47 PM
 * @description: 智能推荐-CE策略返回案件信息
 */
@Data
public class RecommendFeignPollCaseVO {
    private Integer code;
    private String message;
    private String caseNumber;
    private String ruleCode;
    private List<Long> contactId;
    private Integer recommendCountLeft;
    private Integer likeCount;
    private String caseStatus;
}
