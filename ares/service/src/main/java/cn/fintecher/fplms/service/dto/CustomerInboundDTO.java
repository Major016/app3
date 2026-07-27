package cn.fintecher.fplms.service.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerInboundDTO {

    @ApiModelProperty("渠道类型")
    private String channelType;

    @ApiModelProperty("会话id")
    private String sessionId;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("客户主叫号码")
    private String ani;

    @ApiModelProperty("客户姓名")
    private String customerName;

    @ApiModelProperty("振铃/拨号时间")
    private String ringDialTime;

    @ApiModelProperty("挂机时间")
    private Date releasedTime;

    @ApiModelProperty("业务类型")
    private String bizType;

}
