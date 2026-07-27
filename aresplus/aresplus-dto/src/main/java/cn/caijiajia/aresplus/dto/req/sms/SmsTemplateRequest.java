package cn.caijiajia.aresplus.dto.req.sms;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SmsTemplateRequest {


    @ApiModelProperty("逾期天数")
    private Integer overDueDays;

    @ApiModelProperty("联系人类型")
    private String mobileType;

    @ApiModelProperty("联系人id")
    private Long contId;
}
