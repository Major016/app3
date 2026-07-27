package cn.fintecher.fplms.service.model.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 按案件号查询停催信息请求参数
 */
@Data
public class CaseStopInfoRequest {

    /**
     * 客户号
     */
    @NotBlank(message = "caseNumber不能为空")
    private String caseNumber;
}
