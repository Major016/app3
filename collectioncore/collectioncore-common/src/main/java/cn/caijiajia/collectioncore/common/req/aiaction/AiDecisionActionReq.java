package cn.caijiajia.collectioncore.common.req.aiaction;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * ai策略动作执行请求参数
 *
 * @author yaosongbing
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "AiDecisionActionReq", description = "ai策略动作执行请求参数")
public class AiDecisionActionReq {


    /**
     * 关联execution_timeline.execution_id
     */
    @ApiModelProperty(value = "关联execution_timeline.execution_id", required = true)
    @NotBlank(message = "执行id不能为空")
    private String executionId;

    /**
     * 动作唯一ID（决策侧返回，on_event 回调时原样携带）
     */
    @ApiModelProperty(value = "动作唯一ID（决策侧返回，on_event 回调时原样携带）", required = true)
    @NotBlank(message = "动作唯一ID不能为空")
    private String actionId;


    /**
     * 案件号
     */
    @ApiModelProperty(value = "案件号", required = true)
    @NotBlank(message = "案件号不能为空")
    private String caseId;


    /**
     * 用户ID
     */
    @ApiModelProperty(value = "用户ID", required = true)
    @NotBlank(message = "用户ID不能为空")
    private String uid;

    /**
     * 所属日期
     */
    @ApiModelProperty(value = "所属日期", required = true)
    @NotNull(message = "所属日期不能为空")
    private Date scheduleDate;


    /**
     * 动作类型CALL_SELF:AI 自动外呼
     * CALL_THIRD:三方催收外呼
     * SEND_SMS:发送催收短信
     * DEDUCTION:发起代扣
     */
    @ApiModelProperty(value = "动作类型CALL_SELF:AI 自动外呼|CALL_THIRD:三方催收外呼|SEND_SMS:发送催收短信|DEDUCTION:发起代扣", required = true)
    @NotBlank(message = "动作类型不能为空")
    private String actionType;


    /**
     * 动作入参JSON（决策侧返回的完整 params)
     */
    @ApiModelProperty(value = "动作入参JSON（决策侧返回的完整 params)", required = true)
    @NotNull(message = "动作入参不能为空")
    private JSONObject paramsJson;


    /**
     * 是否来自决策降级：0-正常，1-降级（复用 decision_api_log 上次决策）
     */
    @ApiModelProperty(value = "是否来自决策降级：0-正常，1-降级（复用 decision_api_log 上次决策）", required = true)
    private Integer isFallback;




}
