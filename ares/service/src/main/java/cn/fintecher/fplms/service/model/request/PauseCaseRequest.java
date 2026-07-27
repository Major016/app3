package cn.fintecher.fplms.service.model.request;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.CaseHaltCategory;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.Objects;

/**
 * @Author: jian.li
 * @Description: 停催案件Request
 * @Date 2018/9/28
 */
@Data
public class PauseCaseRequest extends CaseApplyRecordCommonRequest {

    @ApiModelProperty(value = "停催时间")
    private Date pauseTime;

    @ApiModelProperty(value = "客户联系人ID")
    private Long personalContractId;

    @ApiModelProperty("客户地址Id")
    private Long personalAddressId;

    @ApiModelProperty(value = "停催类型")
    @NotNull(message = "{caseApplyRecord.caseHaltCategory.is.required}")
    private CaseHaltCategory caseHaltCategory;

    @ApiModelProperty(value = "停催到期时间")
    @NotNull(message = "{caseApplyRecord.pauseCase.date.is.required}")
    private Date leaveDueDate;

    @Override
    public void valid() {
        super.valid();
        if ((Objects.equals(this.caseHaltCategory, CaseHaltCategory.TEL_HALT) || Objects.equals(this.caseHaltCategory, CaseHaltCategory.MESSAGE_HALT)) && (Objects.isNull(this.personalContractId))) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "请选择联系人");

        }
        if (Objects.equals(this.caseHaltCategory, CaseHaltCategory.LETTER_HALT) && Objects.isNull(this.personalAddressId)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "请选择地址");
        }
    }
}
