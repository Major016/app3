package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.entity.domain.SmsRecord;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by wugq on 2021/1/30 14:32
 */
@Data
public class SmsRecordSyncRequest {
    @ApiModelProperty(value = "地址对象")
    private SmsRecord smsRecord;
}
