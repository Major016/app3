package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall;

import lombok.*;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/15 9:44
 */

@Getter
@Setter
@Builder
@Table(name = "ai_call_chat_log")
@NoArgsConstructor
@AllArgsConstructor
public class AiCallChatLog {

    @Id
    private Long id;
    private String bizSerial;
    private String conversationId;
    private String role;
    private String beginTime;
    private String endTime;
    private String content;
    private String node;
    private String intention;
    private Date updatedAt;
    private Date createdAt;
    private Boolean delFlag;
    private String callSerial;
}
