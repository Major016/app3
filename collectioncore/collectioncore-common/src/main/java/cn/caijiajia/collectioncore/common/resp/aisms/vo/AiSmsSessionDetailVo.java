package cn.caijiajia.collectioncore.common.resp.aisms.vo;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 交互式短信会话上下文信息
 * @author pengfeng
 * @version 1.0
 * @date 2024/4/25 17:12
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiSmsSessionDetailResp", description = "交互式短信会话上下文信息")
public class AiSmsSessionDetailVo {
    @ApiModelProperty("会话id")
    private String sessionId;

    @ApiModelProperty("短信内容")
    private String smsContext;

    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("短信发送或接收时间")
    private Date sendOrReveivedTime;

    @ApiModelProperty("交互方向：SEND—发送,RECEIVE—接收")
    private String sendRole;

    @ApiModelProperty("短信流水号")
    private String smsSerial;

    /**
     * 当role为C展示的是nlu识别结果
     * 当role时AI展示的是通知中心短信模板名称
     */
    @ApiModelProperty("标签")
    private String label;

    @ApiModelProperty("创建人")
    private String createdBy;
}
