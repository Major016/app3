package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.entity.managentment.SmsTemplate;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class SmsTemplateSyncRequest {
    @ApiModelProperty(value = "短信模板")
    private SmsTemplate smsTemplate;

    @ApiModelProperty(value = "操作类型 0-新增 1-修改 2-删除")
    private Integer type;

    @ApiModelProperty(value = "短信模板集合")
    private List<SmsTemplate> smsTemplateList;
}
