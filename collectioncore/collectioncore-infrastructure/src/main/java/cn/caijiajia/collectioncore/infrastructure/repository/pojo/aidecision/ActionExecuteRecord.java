package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

/**
 * 动作执行明细，含准入校验结果和渠道执行状态
 *
 * @author admin
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "action_execute_record")
public class ActionExecuteRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @ApiModelProperty("主键")
    private Long id;

    /**
     * 动作唯一 ID（决策侧返回，on_event 回调时原样携带）
     * 默认值：''
     */
    @Column(name = "action_id")
    @ApiModelProperty("动作唯一 ID（决策侧返回，on_event 回调时原样携带）")
    private String actionId;

    /**
     * 关联 execution_timeline.execution_id
     * 默认值：''
     */
    @Column(name = "execution_id")
    @ApiModelProperty("关联 execution_timeline.execution_id ")
    private String executionId;

    /**
     * 调用下游具体动作的流水号
     * 默认值：''
     */
    @Column(name = "biz_serial")
    @ApiModelProperty("调用下游具体动作的流水号")
    private String bizSerial;

    /**
     * 案件号
     * 默认值：''
     */
    @Column(name = "case_id")
    @ApiModelProperty("案件号")
    private String caseId;

    /**
     * 用户 ID
     * 默认值：''
     */
    @Column(name = "uid")
    @ApiModelProperty("用户 ID")
    private String uid;

    @Column(name = "schedule_date")
    @ApiModelProperty("所属日期")
    private Date scheduleDate;

    /**
     * 动作类型CALL_SELF:AI 自动外呼|CALL_THIRD:三方催收外呼|SEND_SMS:发送催收短信|INITIATE_DEDUCTION:发起代扣|INITIATE_DISCOUNT:发起减免方案|SEND_LAWYER_LETTER:发送律师函
     * 默认值：''
     */
    @Column(name = "action_type")
    @ApiModelProperty("动作类型CALL_SELF:AI 自动外呼|CALL_THIRD:三方催收外呼|SEND_SMS:发送催收短信|INITIATE_DEDUCTION:发起代扣|INITIATE_DISCOUNT:发起减免方案|SEND_LAWYER_LETTER:发送律师函")
    private String actionType;


    @Column(name = "params_json")
    @ApiModelProperty("动作入参 JSON（决策侧返回的完整 params，见业务设计 §8.3）")
    private String paramsJson;

    /**
     * 经营计划校验结果：PASS / BLOCK / TIMEOUT / CIRCUIT_OPEN
     * 默认值：'PASS'
     */
    @Column(name = "gate_result")
    @ApiModelProperty("经营计划校验结果：PASS / BLOCK / TIMEOUT / CIRCUIT_OPEN")
    private String gateResult;

    /**
     * 经营计划校验耗时（毫秒）
     * 默认值：0
     */
    @Column(name = "gate_latency_ms")
    @ApiModelProperty("经营计划校验耗时（毫秒）")
    private Integer gateLatencyMs;

    /**
     * 执行状态：PENDING / DISPATCHED / EXECUTING / SUCCESS / FAILED / TIMEOUT / IGNORE
     * 默认值：'PENDING'
     */
    @Column(name = "execute_status")
    @ApiModelProperty("执行状态：PENDING / DISPATCHED / EXECUTING / SUCCESS / FAILED / TIMEOUT / IGNORE")
    private String executeStatus;

    @Column(name = "result_json")
    @ApiModelProperty("渠道返回结果 JSON（异步回调写入）")
    private String resultJson;

    @Column(name = "callback_at")
    @ApiModelProperty("渠道回调时间")
    private Date callbackAt;

    /**
     * 是否来自决策降级：0-正常，1-降级（复用 decision_api_log 上次决策）
     * 默认值：0
     */
    @Column(name = "is_fallback")
    @ApiModelProperty("是否来自决策降级：0-正常，1-降级（复用 decision_api_log 上次决策）")
    private Byte isFallback;

    /**
     * 创建人
     * 默认值：'SYS'
     */
    @Column(name = "created_by")
    @ApiModelProperty("创建人")
    private String createdBy;

    /**
     * 更新人
     * 默认值：'SYS'
     */
    @Column(name = "updated_by")
    @ApiModelProperty("更新人")
    private String updatedBy;

    @Column(name = "created_at")
    @ApiModelProperty("创建时间")
    private Date createdAt;

    @Column(name = "updated_at")
    @ApiModelProperty("更新时间")
    private Date updatedAt;
}
