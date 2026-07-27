package cn.fintecher.fplms.service.model.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: RecommendUpdateCaseInfoRequest
 *
 * @author: feiyang.duan
 * @date: 2022/12/12 11:54 AM
 * @description: 更新推荐案件信息
 */
@Data
public class RecommendUpdateCaseInfoRequest {
    /**
     * 场景
     */
    private String scene;
    /**
     * 案件号
     */
    @NotBlank(message = "caseNumber is not null")
    private String caseNumber;
    /**
     * 案件状态
     */
    private String caseStatus;
    /**
     * 催收员Id
     */
    private Long recentCollectorId;
}
