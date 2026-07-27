package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.CaseType;
import cn.fintecher.fplms.common.enums.TriggerAction;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Id;
import javax.persistence.ManyToOne;
import java.util.Date;

/**
 * @author
 */
@ApiModel()
@Data
public class TurnRecordResponse {

    @Id
    private Long id;

    @ApiModelProperty("案件类型")
    private CaseType caseType;

    @ApiModelProperty("触发动作")
    private TriggerAction triggerAction;

    @ApiModelProperty("案件id")
    @ManyToOne
    private CaseInfo caseInfo;

    @ApiModelProperty(notes = "案件流转时间")
    private Date caseTurnTime;

    @ApiModelProperty(value = "逾期期数")
    private String overduePeriod;

    @ApiModelProperty("逾期天数")
    private Integer overdueDays;

    @ApiModelProperty("催收员或受托方名称")
    private String name;

    @ApiModelProperty("操作人姓名")
    private String operatorRealName;

    @ApiModelProperty("操作说明")
    private String operationInstruction;
}
