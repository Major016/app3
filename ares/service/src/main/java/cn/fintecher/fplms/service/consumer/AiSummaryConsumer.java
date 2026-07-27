package cn.fintecher.fplms.service.consumer;

import cn.fintecher.fplms.common.bo.AiSummaryCompletedMsg;
import cn.fintecher.fplms.service.service.AiSummaryService;
import cn.fintecher.fplms.service.service.node.slot.WorkCallInMsg;
import cn.fintecher.fplms.service.service.node.slot.WorkCallInSlot;
import com.yomahub.liteflow.core.FlowExecutor;
import com.yomahub.liteflow.entity.data.LiteflowResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * The type Ai summary consumer.
 */
@Component
@Slf4j
public class AiSummaryConsumer {

    @Autowired
    private AiSummaryService aiSummaryService;

    /**
     * On message.
     *
     * @param aiSummaryCompletedMsg the ai summary completed msg
     */
    public void onMessage(@Payload AiSummaryCompletedMsg aiSummaryCompletedMsg) {
        aiSummaryService.onMessage(aiSummaryCompletedMsg);
    }

}
