package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.ApplyCategory;
import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @Author: SunHao
 * @Description: 留案案件Request
 * @Date 2018/10/11
 */
@Data
public class ApplyCaseStayRequest extends CaseApplyRecordCommonRequest {

    @ApiModelProperty("ID集合，主ID，传入")
    @NotEmpty(message = "审批ID集合为空")
    private List<Long> caseIds;

    @ApiModelProperty("申请说明")
    @NotBlank(message = "申请说明为空")
    private String applyDescription;

    @ApiModelProperty(value = "案件号", hidden = true)
    @NotBlank(message = "案件号为空")
    private String caseNumber;

    @ApiModelProperty(value = "申请类型")
    @NotNull(message = "申请类型为空")
    private ApplyCategory applyCategory;

    @ApiModelProperty(value = "留案到期日期", hidden = true)
//    @JsonFormat(pattern="yyyy-MM-dd",timezone="GMT+8")
    @JSONField(format = "yyyy-MM-dd")
    @NotNull(message = "留案到期日期为空")
    private Date caseLeaveDueDate;

    @ApiModelProperty(value = "留案备注")
    @NotBlank(message = "留案备注为空")
    private String remark;

}
