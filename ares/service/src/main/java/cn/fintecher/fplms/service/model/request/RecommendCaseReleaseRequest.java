package cn.fintecher.fplms.service.model.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: RecommendCaseSaveRequest
 *
 * @author: feiyang.duan
 * @date: 2022/12/12 2:21 PM
 * @description:
 */
@Data
public class RecommendCaseReleaseRequest {
    @NotBlank(message = "案件号不能为空")
    private String caseNumber;
}
