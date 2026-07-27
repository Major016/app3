package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.ApplyCategory;
import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.stereotype.Component;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Date;

@Data
@Component
public class CaseApplyForAgentRequest extends CaseApplyRecordCommonRequest {

    @Size(max = 100, message = "案件编号数据超长过100")
    @NotNull(message = "案件编号为空")
    @ApiModelProperty(value = "案件编号", hidden = true)
    private String caseNumber;

    @ApiModelProperty(value = "案件类型")
    @NotNull(message = "案件类型为空")
    private ApplyCategory applyCategory;

    @Size(max = 50, message = "代理经办代号数据超长过50")
    @ApiModelProperty(value = "代理经办代号")
    @NotBlank(message = "代理经办代号为空")
    private String currentAgentCode;

    @ApiModelProperty(value = "代办截止时间", hidden = true)
//    @JsonFormat(pattern="yyyy-MM-dd",timezone="GMT+8")
    @JSONField(format = "yyyy-MM-dd")
    @NotNull(message = "代办截止时间为空")
    private Date backDueDate;

    @Size(max = 50, message = "申请代理人原因数据超长过50")
    @ApiModelProperty("申请代理人原因")
    @NotBlank(message = "申请代理人原因为空")
    private String applyDescription;
}
