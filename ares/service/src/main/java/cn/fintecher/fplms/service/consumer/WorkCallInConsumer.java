package cn.fintecher.fplms.service.consumer;

import cn.fintecher.fplms.service.service.node.slot.WorkCallInMsg;
import cn.fintecher.fplms.service.service.node.slot.WorkCallInSlot;
import com.yomahub.liteflow.core.FlowExecutor;
import com.yomahub.liteflow.entity.data.LiteflowResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
public class WorkCallInConsumer {

    @Resource
    private FlowExecutor flowExecutor;

    public void callIn(@Payload WorkCallInMsg workCallInMsg) {
        LiteflowResponse<WorkCallInSlot> response = flowExecutor.execute2Resp("workCallInEntrance", workCallInMsg, WorkCallInSlot.class);

    }

}
