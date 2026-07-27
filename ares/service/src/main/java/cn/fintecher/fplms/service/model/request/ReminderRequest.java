package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.web.BaseCommonSearchRequest;
import cn.fintecher.fplms.entity.managentment.QReminder;
import cn.fintecher.fplms.entity.managentment.Reminder;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;
import java.util.Set;

@Data
public class ReminderRequest extends BaseCommonSearchRequest {
    @ApiModelProperty("电话码")
    private String phoneCodeId;

//    @ApiModelProperty("催记内容")
//    private  String reminderContent;

    @ApiModelProperty("催记内容配置集合")
    private Set<Reminder> reminders;

    @Override
    public BooleanBuilder generateQueryBuilder(){
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QReminder qReminder = QReminder.reminder;
        if(Objects.nonNull(this.phoneCodeId)){
            booleanBuilder.and(qReminder.phoneCodeId.eq(this.getPhoneCodeId()));
        }
        return  booleanBuilder;
    }
}
