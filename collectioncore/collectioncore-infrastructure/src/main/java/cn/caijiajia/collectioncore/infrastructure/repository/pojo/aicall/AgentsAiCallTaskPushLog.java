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
@Table(name = "agents_ai_call_task_push_log")
@NoArgsConstructor
@AllArgsConstructor
public class AgentsAiCallTaskPushLog {
    @Id
    private Long id;
    private String batchNo;
    private String staffNo;
    private Integer concurrencyNum;
    private String bizSerial;
    private String templateCode;
    private String templateName;
    private String channelCode;
    private String channelName;
    private String uid;
    private String name;
    private String mobile;
    private String param;
    private String outboundObject;
    private String userRelation;
    private String caseNumber;
    private Long contId;
    /**
     *推送前置校验，1:用户黑名单   2:手机号黑名单 3:禁呼规则  4：系统异常  5:成功
     */
    private Integer pushPreStatus;
    /**
     * 推送状态INIT;FAIL;SUCCESS,NEEDLESS
     */
    private String pushStatus;
    /**
     * 推送状态详细描述
     */
    private String pushStatusDetail;
    private Date createdAt;
    private Date updatedAt;
}
