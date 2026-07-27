package cn.caijiajia.collectioncore.common.req.aisms;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import java.util.Map;

/**
 * 交互式短信发送接口请求实体
 * @author liuxiang2640
 * @date 2024/4/24
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiSmsDoSendRequest", description = "交互式短信发送接口请求实体")
public class AiSmsDoSendRequest {

    /**
     * 交互式短信会话ID
     */
    @NotBlank(message = "sessionId不能为空")
    @Length(max = 50)
    private String sessionId;

    @NotBlank
    @ApiModelProperty("经营计划流水")
    private String bizSerial;

    @NotBlank
    @ApiModelProperty("外呼动作流水，全局唯一,作为短信发送记录唯一流水号")
    private String actionSerial;

    @NotBlank
    @ApiModelProperty("经营引擎活动id")
    private String taskId;

    /**
     * 通知中心短信模板code
     */
    @NotBlank(message = "templateCode不能为空")
    @ApiModelProperty("通知中心短信模板号")
    private String templateCode;

    /**
     * 短信模板中占位符参数
     */
    private Map<String,Object> smsContentParam;

    /**
     * 通知中心短信模板大类code（交互式短信回复策略吐出的，在策略中给当前吐出的短信模板一个类别）
     */
    private String templateTypeCode;
    /**
     * 通知中心短信模板大类名称（交互式短信回复策略吐出的，在策略中给当前吐出的短信模板一个类别）
     */
    private String templateTypeName;




}
