package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CaseType;
import cn.fintecher.fplms.common.enums.TriggerAction;
import cn.fintecher.fplms.common.web.BaseSearchRequest;
import cn.fintecher.fplms.entity.domain.QTurnRecord;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;
import java.util.Objects;

/**
 * @author
 */
@ApiModel("案件流转记录")
@Data
public class AllTurnRecordRequest extends BaseSearchRequest {

    @ApiModelProperty(value = "订单号")
    private String caseNumber;

    @ApiModelProperty(value = "批次号")
    private String batchNumber;

    @ApiModelProperty(value = "委托方id")
    private Long principalId;

    @ApiModelProperty(value = "客户姓名")
    private String personalName;

    @ApiModelProperty(value = "身份证号")
    private String idCard;

    @ApiModelProperty(value = "电话号码")
    private String mobileNo;

    @ApiModelProperty(value = "业务团队名称")
    private String partnerName;

    @ApiModelProperty(value ="贷款银行名称")
    private String bankName;

    @ApiModelProperty(value = "案件类型")
    private CaseType caseType;

    @ApiModelProperty(value = "触发动作")
    private TriggerAction triggerAction;

    @ApiModelProperty(value = "流转时间起")
    private Date caseTurnTimeStart;

    @ApiModelProperty(value = "流转时间止")
    private Date caseTurnTimeEnd;

    @ApiModelProperty(value = "逾期期数")
    private String overduePeriod;

    @ApiModelProperty(value = "催收员或受托方名称")
    private String name;

    @ApiModelProperty(value = "操作人姓名")
    private String operatorRealName;

    @ApiModelProperty(value = "放款日期起")
    private Date loanDateStart;

    @ApiModelProperty(value = "放款日期止")
    private Date loanDateEnd;

    @Override
    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder queryBuilder = new BooleanBuilder();
        if (StringUtils.isNotBlank(caseNumber)) {
            queryBuilder.and(QTurnRecord.turnRecord.caseNumber.startsWith(this.caseNumber));
        }
        if (StringUtils.isNotBlank(batchNumber)) {
            queryBuilder.and(QTurnRecord.turnRecord.caseInfo.batchNumber.eq(batchNumber));
        }
        if (StringUtils.isNotBlank(personalName)) {
        }
        if (StringUtils.isNotBlank(idCard)) {
        }
        if (StringUtils.isNotBlank(mobileNo)) {
        }
        if (Objects.nonNull(caseType)) {
            queryBuilder.and(QTurnRecord.turnRecord.caseType.eq(caseType));
        }
        if (Objects.nonNull(triggerAction)) {
            queryBuilder.and(QTurnRecord.turnRecord.triggerAction.eq(triggerAction));
        }
        if (Objects.nonNull(caseTurnTimeStart)) {
            queryBuilder.and(QTurnRecord.turnRecord.caseTurnTime.after(caseTurnTimeStart));
        }
        if (Objects.nonNull(caseTurnTimeEnd)) {
            queryBuilder.and(QTurnRecord.turnRecord.caseTurnTime.before(caseTurnTimeEnd));
        }
        if (Objects.nonNull(overduePeriod)) {
            queryBuilder.and(QTurnRecord.turnRecord.overduePeriod.eq(overduePeriod));
        }
        if (StringUtils.isNotBlank(name)) {
            queryBuilder.and(QTurnRecord.turnRecord.name.startsWith(name));
        }
        if (StringUtils.isNotBlank(operatorRealName)) {
            queryBuilder.and(QTurnRecord.turnRecord.operatorRealName.startsWith(operatorRealName));
        }
        return queryBuilder;
    }
}
