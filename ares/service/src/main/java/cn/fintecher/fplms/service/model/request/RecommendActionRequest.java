package cn.fintecher.fplms.service.model.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: RecommendActionRequest
 *
 * @author: feiyang.duan
 * @date: 2022/12/12 3:52 PM
 * @description:
 */
@Data
public class RecommendActionRequest {
    @NotBlank(message = "请传入案件号")
    private String caseNumber;
    @NotBlank(message = "请传入动作类型")
    private String action;
    @NotBlank(message = "请传入动作发生事件")
    private String startTime;
    private String endTime;
}
