package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.TurnGoal;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @Author: jian.li
 * @Description: 申请流转Request
 * @Date 2018/10/11
 */

@Data
public class CaseTurnApplyRequest extends CaseApplyRecordCommonRequest {

    @ApiModelProperty(value = "流转去向")
    @NotNull(message = "{caseApplyRecord.turnGoal.is.required}")
    private TurnGoal turnGoal;

}
