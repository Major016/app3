package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.CaseType;
import cn.fintecher.fplms.common.enums.TriggerAction;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author
 */
@Data
public class AllTurnRecordResponse {

    @ApiModelProperty(value = "流转记录id")
    private Long id;

    @ApiModelProperty(value = "案件id")
    private Long caseId;

    @ApiModelProperty(value = "订单编号")
    private String caseNumber;

    @ApiModelProperty(value = "批次号")
    private String batchNumber;

    @ApiModelProperty(value = "委托方")
    private String principalName;

    @ApiModelProperty(value = "客户姓名")
    private String personalName;

    @ApiModelProperty(value = "身份证号")
    private String idCard;

    @ApiModelProperty(value = "电话号码")
    private String mobileNo;

    @ApiModelProperty(value ="业务团队名称")
    private String partnerName;

    @ApiModelProperty(value ="贷款银行名称")
    private String bankName;

    @ApiModelProperty(value = "案件类型")
    private CaseType caseType;

    @ApiModelProperty(value = "触发动作")
    private TriggerAction triggerAction;

    @ApiModelProperty(value = "流转时间")
    private Date caseTurnTime;

    @ApiModelProperty(value = "催收员或受托方名称")
    private String name;

    @ApiModelProperty(value = "操作人姓名")
    private String operatorRealName;

    @ApiModelProperty(value = "放款日期")
    private Date loanDate;
}
