package cn.fintecher.fplms.service.model.request;
import cn.fintecher.fplms.entity.domain.QSmsRecord;
import cn.hutool.core.date.DateUtil;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * The type Cloud mobile sms record request.
 */
@Data
public class CloudMobileSmsRecordRequest {
    @ApiModelProperty("客户号")
    private String caseNumber;
    @ApiModelProperty(value = "发送时间--开始时间")
    private Date startTime;

    @ApiModelProperty(value = "发送时间--结束时间")
    private Date endTime;

    @ApiModelProperty(value = "短信类型")
    private String smsType;

    @ApiModelProperty(value = "短信状态")
    private List<Integer> sendStatuss;

    @ApiModelProperty(value = "客户姓名")
    private String customerName;

    @ApiModelProperty(value = "操作人姓名")
    private String operatorRealName;

    /**
     * Generate query builder boolean builder.
     *
     * @return the boolean builder
     */
    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder builder = new BooleanBuilder();
        QSmsRecord smsRecord = QSmsRecord.smsRecord;
        builder.and(smsRecord.caseNumber.eq(caseNumber));
        builder.and(smsRecord.channel.eq("AOCHUANG_CLOUD"));
        if(StringUtils.isNotEmpty(smsType)){
            builder.and(smsRecord.smsType.eq(smsType));
        }
        if(CollectionUtils.isNotEmpty(sendStatuss)){
            builder.and(smsRecord.smsStatus.in(sendStatuss));
        }

        if(StringUtils.isNotEmpty(customerName)){
            builder.and(smsRecord.customerName.eq(customerName));
        }
        if(StringUtils.isNotEmpty(operatorRealName)){
            builder.and(smsRecord.operatorRealName.eq(operatorRealName));
        }

        if (Objects.nonNull(startTime) && Objects.nonNull(endTime)) {
            builder.and(QSmsRecord.smsRecord.createdAt.between(startTime, endTime));
        }

        return builder;
    }

}
