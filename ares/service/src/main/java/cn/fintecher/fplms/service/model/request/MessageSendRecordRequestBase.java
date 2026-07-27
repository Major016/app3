package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.MessageStatus;
import cn.fintecher.fplms.common.web.BaseCommonSearchRequest;
import cn.fintecher.fplms.entity.domain.QMessageSendRecord;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;
import java.util.Objects;

/**
 * @author
 */
@Data
public class MessageSendRecordRequestBase extends BaseCommonSearchRequest {

    @ApiModelProperty("申请号")
    private String caseNumber;

    @ApiModelProperty("案件批次号")
    private String batchNumber;

    @ApiModelProperty("委托方id")
    private Long principalId;

    @ApiModelProperty(value = "客户姓名")
    private String personalName;

    @ApiModelProperty(value = "身份证号码")
    private String idCard;

    @ApiModelProperty(notes = "业务团队名称")
    private String partnerName;

    @ApiModelProperty(notes = "贷款银行名称")
    private String bankName;

    @ApiModelProperty("手机号")
    private String mobileNo;

    @ApiModelProperty("发送状态")
    private MessageStatus messageStatus;

    @ApiModelProperty("发送时间/min")
    private Date createTimeMin;

    @ApiModelProperty("发送时间/max")
    private Date createTimeMax;

    @ApiModelProperty("发送人")
    private String operatorRealName;

    @Override
    public BooleanBuilder generateQueryBuilder() {

        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QMessageSendRecord qMessageSendRecord = QMessageSendRecord.messageSendRecord;
        if (Objects.nonNull(this.caseNumber)) {
            booleanBuilder.and(qMessageSendRecord.caseNumber.in(splitValue(this.caseNumber)));
        }

        if (StringUtils.isNotBlank(this.batchNumber)) {
            booleanBuilder.and(qMessageSendRecord.caseInfo.batchNumber.eq(this.batchNumber));
        }

        if (StringUtils.isNotBlank(this.personalName)) {
//            booleanBuilder.and(qMessageSendRecord.caseInfo.personal.personalName.like(StringUtils.trim(personalName).concat("%")));
        }

        if (StringUtils.isNotBlank(this.idCard)) {
//            booleanBuilder.and(qMessageSendRecord.caseInfo.personal.idCard.eq(this.idCard));
        }

        if (StringUtils.isNotBlank(this.mobileNo)) {
            booleanBuilder.and(qMessageSendRecord.mobileNo.eq(this.mobileNo));
        }

        if (Objects.nonNull(this.messageStatus)) {
            booleanBuilder.and(qMessageSendRecord.messageStatus.eq(this.messageStatus));
        }

        if (Objects.nonNull(this.createTimeMin)) {
            booleanBuilder.and(qMessageSendRecord.timeCreated.goe(this.createTimeMin));
        }

        if (Objects.nonNull(this.createTimeMax)) {
            booleanBuilder.and(qMessageSendRecord.timeCreated.loe(this.createTimeMax));
        }

        if (Objects.nonNull(this.operatorRealName)) {
            booleanBuilder.and(qMessageSendRecord.operatorRealName.like(StringUtils.trim(operatorRealName).concat("%")));
        }
        return booleanBuilder;
    }
}
