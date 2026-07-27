package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/13 13:19
 */

@Getter
@Setter
@Builder
@Table(name = "ai_call_record")
@NoArgsConstructor
@AllArgsConstructor

public class AiCallRecordPushDetail {

    @Id
    @GeneratedValue()
    private Long id;
    private String uid;
    private String outboundObject;
    private String bizPlanSerial;
    private String bizSerial;
    private String templateCode;
    private String templateName;
    private String channelCode;
    private String channelName;
    private String mobile;
    private String taskId;
    private String param;
    private String execStatus;
    private String callStatus;
    private String statusDetail;
    private Integer answerStatus;
    private Date callTime;
    private Date answerTime;
    private Date hangupTime;
    private String duration;
    private String communicationResult;
    private String customTag;
    private String recordUrl;
    private String recordLocalUrl;
    private String hangupPoint;
    private String tenant;
    private Boolean delFlag;
    private String userRelation;
    private String caseNumber;
    private Long contId;
    private Date updatedAt;
    private Date createdAt;
}
