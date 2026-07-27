package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 *  @author: qijigui
 * @Date: 2018-10-12 11:09
 * @Description:
 */
@Data
public class DerateApplyRequest extends CaseApplyRecordCommonRequest {

    @ApiModelProperty("减免金额")
    private BigDecimal derateAmount;

    @ApiModelProperty("减免材料Ids")
    private List<Long> fileIds;

}
