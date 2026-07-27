package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;


/**
 * @author andone1024
 */
@Getter
@Setter
@Builder
@Table(name = "ai_call_record_push")
@NoArgsConstructor
@AllArgsConstructor
public class AiCallRecordPush {
    @Id
    private Long id;
    private String bizPlanSerial;
    private String outboundObject;
    private String taskId;
    private String bizSerial;
    private String templateCode;
    private String templateName;
    private String channelCode;
    private String channelName;
    private String uid;
    private String mobile;
    private String caseNumber;
    private Long contId;
    private String userRelation;

    private String param;
    /**
     *推送前置校验，1:用户黑名单   2:手机号黑名单 3:禁呼规则  4：系统异常  5:成功
     */
    private Integer pushPreStatus;
    /**
     * 推送状态INIT;FAIL;SUCCESS,NEEDLESS
     */
    private String pushStatus;
    /**
     * 最后一次推送失败原因
     */
    private String lastPushFailReason;
    private Integer pushCount;
    private Date createdAt;
    private Date updatedAt;
}
