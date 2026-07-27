package cn.fintecher.fplms.service.model.response;

import lombok.Data;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: RecommendCaseInfoResponse
 *
 * @author: feiyang.duan
 * @date: 2022/12/7 5:31 PM
 * @description: 案件推荐的案件详情
 */
@Data
public class RecommendCaseInfoResponse {
    private String caseNumber;
    private int likeStatus;
}
