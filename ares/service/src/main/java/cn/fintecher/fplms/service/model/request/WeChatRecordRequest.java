package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.Relationship;
import cn.fintecher.fplms.common.enums.SendResult;
import cn.fintecher.fplms.entity.domain.QWechatRecord;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;
import java.util.Objects;

@Data
public class WeChatRecordRequest {

    @ApiModelProperty(notes = "账户号")
    private String caseNumber;

    @ApiModelProperty(value = "联系人类型")
    private Relationship relation;

    @ApiModelProperty(value = "发送状态")
    private SendResult sendResult;

    @ApiModelProperty("客户号")
    private String personalNo;

    @ApiModelProperty("客户姓名")
    private String personalName;

    @ApiModelProperty("证件号码")
    private String idCard;

    @ApiModelProperty(value = "手机号")
    private String  mobileNo;

    @ApiModelProperty(value = "微信号")
    private String  wechatAccount;

    @ApiModelProperty(value = "所属队列")
    private String  queueCode;

    @ApiModelProperty("发送时间Min")
    private Date createdTimeMin;

    @ApiModelProperty("发送时间Max")
    private Date createdTimeMax;

    @ApiModelProperty("发送人")
    private String createName;

    public BooleanBuilder generaterBooleanBuilder(){
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QWechatRecord qWechatRecord = QWechatRecord.wechatRecord;
        if (StringUtils.isNotBlank(this.caseNumber)) {
            booleanBuilder.and(qWechatRecord.caseNumber.startsWith(this.caseNumber));
        }
        if (Objects.nonNull(this.relation)) {
            booleanBuilder.and(qWechatRecord.relation.loe(this.relation));
        }
        if (Objects.nonNull(this.sendResult)) {
            booleanBuilder.and(qWechatRecord.sendResult.goe(this.sendResult));
        }
        if (StringUtils.isNotBlank(this.personalNo)) {
            booleanBuilder.and(qWechatRecord.personalNo.startsWith(this.personalNo));
        }
        if (StringUtils.isNotBlank(this.personalName)) {
            booleanBuilder.and(qWechatRecord.personalName.startsWith(this.personalName));
        }
        if (StringUtils.isNotBlank(this.idCard)) {
            booleanBuilder.and(qWechatRecord.idCard.startsWith(this.idCard));
        }
        if (StringUtils.isNotBlank(this.mobileNo)) {
            booleanBuilder.and(qWechatRecord.mobileNo.startsWith(this.mobileNo));
        }
        if (StringUtils.isNotBlank(this.wechatAccount)) {
            booleanBuilder.and(qWechatRecord.wechatAccount.startsWith(this.wechatAccount));
        }
        if (StringUtils.isNotBlank(this.queueCode)) {
            booleanBuilder.and(qWechatRecord.queueCode.startsWith(this.queueCode));
        }
        if (StringUtils.isNotBlank(this.createName)) {
            booleanBuilder.and(qWechatRecord.createName.startsWith(this.createName));
        }
        if (Objects.nonNull(this.createdTimeMin)) {
            booleanBuilder.and(qWechatRecord.createdTime.after(this.createdTimeMin));
        }
        if (Objects.nonNull(this.createdTimeMax)) {
            booleanBuilder.and(qWechatRecord.createdTime.before(this.createdTimeMax));
        }
        return booleanBuilder;
    }
}
