package cn.fintecher.fplms.service.model.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: RecommendPollCaseRequest
 *
 * @author: feiyang.duan
 * @date: 2022/12/12 10:53 AM
 * @description:
 */
@Data
public class RecommendCaseLikeRequest {

    @NotBlank
    private String caseNumber;

    /**
     * 点赞类型 1=点赞 0=取消点赞
     */
    @NotNull
    private Integer type;
}
