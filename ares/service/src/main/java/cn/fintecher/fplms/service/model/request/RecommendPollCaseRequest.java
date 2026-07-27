package cn.fintecher.fplms.service.model.request;

import lombok.Data;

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
public class RecommendPollCaseRequest {
    @NotNull
    private Boolean nextFlag;
}
