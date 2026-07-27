package cn.fintecher.fplms.service.job.sendmessage;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/4/3
 */
@ApiModel("催记消息体")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CaseFollowUpRecordMsg {
    private Long followupRecordId;
    private String uid;
    private String caseNumber;
    private String deviceId;
    private Integer simSlot;
    private Long contId;
    private String ruleCode;
    private Integer overdueDays;
    private String callId;
    private String socialRelations;
    private String phoneType;
    private String phone;
    private String operatorUserName;
    private String agentExt;
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date callTime;
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date operatorTime;
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date answerTime;
    private String deptName;
    private String phoneCircuitPrefix;
    private Integer callType;
    private String phoneCode;
    private double followAmount;
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date checkTime;
    private String inboundReason;
    private String source;
    private String sourceScene;
    private String contactServiceId;
    /**
     * 短信模板Code发送次数统计
     */
    private List<TemplateCodeSendCount> templateCodeAndSendCount;
}
