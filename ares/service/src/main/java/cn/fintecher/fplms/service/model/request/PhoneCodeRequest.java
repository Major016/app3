package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.State;
import cn.fintecher.fplms.common.web.BaseCommonSearchRequest;
import cn.fintecher.fplms.entity.managentment.QPhoneCode;
import cn.fintecher.fplms.entity.managentment.Reminder;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;
import java.util.Set;

@Data
public class PhoneCodeRequest extends BaseCommonSearchRequest {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("电话码")
    private String telephoneCode;

    @ApiModelProperty("电话码释义")
    private String phoneCodeParaphrase;

    @ApiModelProperty("行动码")
    private String actionCode;

    @ApiModelProperty("行动码释义")
    private String actionCodeParaphrase;

    @ApiModelProperty("是否联系到人")
    private State isCanContactPerson;

    @ApiModelProperty("是否联系到本人")
    private State isCanContactSelf;

    @ApiModelProperty("优先级")
    private String priority;

    @ApiModelProperty("启用状态")
    @Enumerated(EnumType.STRING)
    private CommonState enabledStatus;

    @ApiModelProperty("承诺金额与复核时间是否必填")
    @Enumerated(EnumType.STRING)
    private CommonFlag moneyTimeRequire;

    @ApiModelProperty("是否是ptp YES是 NO否")
    @Enumerated(EnumType.STRING)
    private State ptpStatus;

    @ApiModelProperty("催收方式")
    private String collectionType;

//    @ApiModelProperty(notes = "催收方式")
//    @Enumerated(EnumType.STRING)
//    private RuleCategory ruleCategory;

    @ApiModelProperty("用途")
    private String purpose;

    @ApiModelProperty("催记内容配置集合")
    private Set<Reminder> reminders;

    @ApiModelProperty("是否可见")
    private Integer visible;

    @ApiModelProperty("客户号")
    private String caseNumber;

    @Override
    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QPhoneCode qPhoneCode = QPhoneCode.phoneCode;
        if (StringUtils.isNotBlank(this.telephoneCode)) {
            booleanBuilder.and(qPhoneCode.telephoneCode.eq(this.telephoneCode));
        }
        if (StringUtils.isNotBlank(this.phoneCodeParaphrase)) {
            booleanBuilder.and( qPhoneCode.phoneCodeParaphrase.eq(this.phoneCodeParaphrase));
        }
        if (Objects.nonNull(this.actionCode)) {
            booleanBuilder.and( qPhoneCode.actionCode.eq(actionCode));
        }
        if (Objects.nonNull(this.actionCodeParaphrase)) {
            booleanBuilder.and( qPhoneCode.actionCodeParaphrase.eq(this.actionCodeParaphrase));
        }
        if (Objects.nonNull(this.isCanContactPerson)) {
            booleanBuilder.and( qPhoneCode.isCanContactPerson.eq(this.isCanContactPerson));
        }
        if (Objects.nonNull(this.isCanContactSelf)) {
            booleanBuilder.and( qPhoneCode.isCanContactSelf.eq(this.isCanContactSelf));
        }
        if (Objects.nonNull(this.priority)) {
            booleanBuilder.and( qPhoneCode.priority.eq(this.priority));
        }
        if (Objects.nonNull(this.enabledStatus)) {
            booleanBuilder.and( qPhoneCode.enabledStatus.eq(this.enabledStatus));
        }
        if (Objects.nonNull(this.collectionType)) {
            booleanBuilder.and(qPhoneCode.collectionType.contains(this.collectionType));
        }
        return booleanBuilder;
    }
}
