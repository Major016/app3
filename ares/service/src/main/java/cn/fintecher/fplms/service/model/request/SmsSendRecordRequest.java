package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.entity.domain.QSmsRecord;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;

/**
 *  @author guoqiang.ma
 */
@Data
public class SmsSendRecordRequest {

    @ApiModelProperty("案件ID")
    private Long caseId;

    @ApiModelProperty("客户号")
    private String caseNumber;

    @ApiModelProperty("发送状态1:成功，2：失败")
    private Integer smsStatus;

    @ApiModelProperty(value = "发送时间--开始时间")
    private Date startTime;

    @ApiModelProperty(value = "发送时间--结束时间")
    private Date endTime;

    @ApiModelProperty(value = "队列名称")
    private String queueName;


    @ApiModelProperty(value = "短信码")
    private String templateCode;

    @ApiModelProperty(value = "联系人姓名")
    private String customerName;

    @ApiModelProperty(value = "社会关系")
    private String customerRelationship;

    @ApiModelProperty(value = "短信模版标题")
    private String templateName;

    @ApiModelProperty(value = "操作人")
    private String operatorRealName;

    @ApiModelProperty(value = "发送渠道")
    private String channel;


    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder builder = new BooleanBuilder();
        QSmsRecord smsRecord = QSmsRecord.smsRecord;
        if(StringUtils.isNotEmpty(templateCode)){
            builder.and(smsRecord.templateCode.eq(templateCode));
        }
        if(StringUtils.isNotEmpty(customerName)){
            builder.and(smsRecord.customerName.eq(customerName));
        }
        if(StringUtils.isNotEmpty(customerRelationship)){
            builder.and(smsRecord.customerRelationship.like("%" + customerRelationship + "%"));
        }
        if(StringUtils.isNotEmpty(templateName)){
            builder.and(smsRecord.templateName.like("%" + templateName + "%"));
        }
        if(StringUtils.isNotEmpty(operatorRealName)){
            builder.and(smsRecord.operatorRealName.eq(operatorRealName));
        }
        if(!StringUtils.isBlank(channel)){
            builder.and(smsRecord.channel.eq(this.channel));
        }else{
            builder.and(smsRecord.channel.ne("AOCHUANG_CLOUD"));
        }
        return builder;
    }


}
