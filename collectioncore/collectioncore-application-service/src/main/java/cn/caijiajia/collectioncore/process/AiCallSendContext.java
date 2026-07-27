package cn.caijiajia.collectioncore.process;

import cn.caijiajia.collectioncore.domain.enums.AnswerStatus;
import cn.caijiajia.collectioncore.domain.enums.CallStatus;
import cn.caijiajia.collectioncore.domain.enums.ExecModel;
import cn.caijiajia.collectioncore.domain.enums.ExecStatus;
import cn.caijiajia.collectioncore.domain.enums.StatusDetail;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallChatLog;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallTemplate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/18 17:52
 * Ai外呼请求上下文
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AiCallSendContext{

    private String bizSerial;

    private String uid;

    private String mobile;

    private String name;

    private String taskId;

    private String templateCode;

    private ExecModel execModel;

    private ExecStatus execStatus;

    private StatusDetail statusDetail;

    private AnswerStatus answerStatus;

    private CallStatus callStatus;

    private AiCallRecord aiCallRecord;

    private AiCallTemplate aiCallTemplate;

    private List<AiCallChatLog> callChatLogList;
}
