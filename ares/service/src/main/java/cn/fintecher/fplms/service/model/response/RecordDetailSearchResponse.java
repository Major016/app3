package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.ReasonCode;
import cn.fintecher.fplms.entity.domain.RecordDetailSearch;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.util.Date;

@Data
public class RecordDetailSearchResponse extends RecordDetailSearch {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty(value = "产品编号")
    private String productNo;
    @ApiModelProperty(value = "逾期天数")
    private Integer overdueDays;
    @ApiModelProperty(value = "入催原因码")
    @Enumerated(EnumType.STRING)
    private ReasonCode reasonCode;
    @ApiModelProperty(value = "队列代码")
    private String queueCode;
    @ApiModelProperty(value = "账单日")
    private Date billDate;
}
