package cn.caijiajia.collectioncore.common.req.aisms;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Range;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * 交互式短信流水记录分页查询
 * @author pengfeng
 * @version 1.0
 * @date 2024/4/24 16:12
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiSmsRecordQueryRequest", description = "交互式短信记录分页查询")
public class AiSmsRecordQueryRequest {
    @NotNull(message = "查询页数不能为空")
    @ApiModelProperty("查询页数")
    private Integer pageNo;

    @NotNull(message = "查询数量不能为空")
    @ApiModelProperty("查询数量")
    private Integer pageSize;

    @ApiModelProperty("排序规则")
    private String sortCondition;

    @NotNull(message = "开始时间不能为空")
    @ApiModelProperty("发送或接收开始时间")
    private Date startTime;

    @NotNull(message = "结束时间不能为空")
    @ApiModelProperty("发送或接收结束时间")
    private Date endTime;

    @ApiModelProperty("短信流水号")
    private String smsSerial;

    @ApiModelProperty("会话id")
    private String sessionId;

    @ApiModelProperty("接收短信手机号")
    private String receivePhone;

    @ApiModelProperty("通知中心短信模板name")
    private String templateName;

    @ApiModelProperty("通知中心短信模板code")
    private String templateCode;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("策略模板name")
    private List<String> strategyTemplateName;

    @NotNull(message = "租户不能为空")
    @ApiModelProperty("租户")
    private List<String> tenent;

    @ApiModelProperty("交互方向")
    private List<String> sendRole;

    @ApiModelProperty("NLU识别结果")
    private String nluResult;

    @ApiModelProperty("发送对象")
    private String sendTargetCode;

    @ApiModelProperty("nlu模型")
    private List<String> nluCode;

}
