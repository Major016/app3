package cn.caijiajia.collectioncore.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author liuxiang2640
 * @date 2023/12/8
 * description: 外呼任务推送BO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AICallTaskPushBo {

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
    private Date pushTime;
}
