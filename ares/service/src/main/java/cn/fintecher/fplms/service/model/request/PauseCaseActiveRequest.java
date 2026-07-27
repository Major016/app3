package cn.fintecher.fplms.service.model.request;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.CaseActiveCategory;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Objects;

/**
 * @Author: jian.li
 * @Description: 停催激活请求Request
 * @Date 2018/10/18
 */
@Data
public class PauseCaseActiveRequest extends CaseApplyRecordCommonRequest {

    @ApiModelProperty(value = "客户联系人ID")
    private Long personalContractId;

    @ApiModelProperty(value = "激活类型")
    @NotNull(message = "{caseApplyRecord.caseHaltCategory.is.required}")
    private CaseActiveCategory caseActiveCategory;

    @Override
    public void valid() {
        super.valid();
        if ((Objects.equals(this.caseActiveCategory, CaseActiveCategory.TEL_ACTIVE) || Objects.equals(this.caseActiveCategory, CaseActiveCategory.MESSAGE_ACTIVE)) && (Objects.isNull(this.personalContractId))) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "请选择联系人");
        }
    }

}
