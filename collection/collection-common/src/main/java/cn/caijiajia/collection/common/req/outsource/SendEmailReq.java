package cn.caijiajia.collection.common.req.outsource;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "委外自动化--发送邮件请求体")
public class SendEmailReq {

    @ApiModelProperty("邮件主题")
    private String theme;
}
