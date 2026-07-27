package cn.fintecher.fplms.service.config;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginTypeConfig {

    @ApiModelProperty("渠道")
    private String requestChannel;

    @ApiModelProperty("渠道名称")
    private String channelName;

    @ApiModelProperty("消息code")
    private String msgCode;

}
