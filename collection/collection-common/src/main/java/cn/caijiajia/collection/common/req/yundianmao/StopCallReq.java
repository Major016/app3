package cn.caijiajia.collection.common.req.yundianmao;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class StopCallReq {

    private String sourceCode;
    @NotBlank(message = "案件号不能为空")
    private String caseNumber; //案件进件号
}
