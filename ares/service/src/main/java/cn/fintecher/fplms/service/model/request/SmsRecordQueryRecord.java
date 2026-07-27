package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.entity.domain.QSmsRecord;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.Objects;

@Data
public class SmsRecordQueryRecord {


    @ApiModelProperty("客户号")
    private String caseNumber;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("uid")
    private String templateCode;

    @ApiModelProperty(value = "发送时间--开始时间")
    private Date startTime;

    @ApiModelProperty(value = "发送时间--结束时间")
    private Date endTime;

    private Integer page;

    private Integer size;

    /********************************************************/


    @ApiModelProperty(value = "账户号")
    private String accountNum;

    @ApiModelProperty(value = "与客户关系")
    private String customerRelationship;

    @ApiModelProperty("客户姓名")
    private String customerName;

    @ApiModelProperty("手机号")
    private String phone;

    @ApiModelProperty("身份证号")
    private String idCard;

    @ApiModelProperty("所属队列")
    private String queueName;

    @ApiModelProperty("模板名称")
    private String templateName;

    @ApiModelProperty("短容信内")
    private String smsContent;

    @ApiModelProperty("经办账号")
    private Long handCode;

    @ApiModelProperty("发送状态")
    private Integer smsStatus;


    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder queryBuilder = new BooleanBuilder();

        QSmsRecord qSmsRecord = QSmsRecord.smsRecord;

        if (!StringUtils.isEmpty(this.caseNumber)) {
            queryBuilder.and(qSmsRecord.caseNumber.eq(this.caseNumber));
        }
        if (!StringUtils.isEmpty(this.templateCode)) {
            queryBuilder.and(qSmsRecord.templateCode.eq(this.templateCode));
        }
        if (Objects.nonNull(this.startTime)) {
            queryBuilder.and(qSmsRecord.createdAt.after(this.startTime));
        }
        if (Objects.nonNull(this.endTime)) {
            queryBuilder.and(qSmsRecord.createdAt.before(this.endTime));
        }

        return queryBuilder;
    }

}
