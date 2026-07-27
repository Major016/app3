package cn.caijiajia.collectioncore.service.aiaction.executor;

import cn.caijiajia.collectioncore.domain.bo.aiaction.CaseStopEventDetail;
import cn.caijiajia.collectioncore.domain.bo.aiaction.CaseStopMsg;
import cn.caijiajia.collectioncore.domain.enums.aiaction.AiDecisionEventType;
import cn.caijiajia.collectioncore.domain.enums.aiaction.StopTypeEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.EventExecuteRecord;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSON;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

/**
 * 停催事件执行器
 *
 * @author yaosongbing
 **/
@Service
public class CaseStopAiDecisionEventExecutor extends AbstractAiDecisionEventExecutor {

    /**
     * 执行停催事件的具体处理逻辑。
     *
     * @param eventExecuteRecord 事件执行记录
     * @return 事件详情
     */
    @Override
    protected void doExecute(EventExecuteRecord eventExecuteRecord) {
        CaseStopMsg caseStopMsg = JSON.parseObject(eventExecuteRecord.getEventJson(), CaseStopMsg.class);
        if (Objects.isNull(caseStopMsg)) {
            throw new CjjServerException(10001, "停催事件参数为空");
        }
        aiDecisionOnEventService.handleExecuteEventSuccess(eventExecuteRecord, CaseStopEventDetail.builder()
                .caseStopStartDate(caseStopMsg.getStopStart())
                .caseStopEndDate(caseStopMsg.getStopEnd())
                .caseStopType(Optional.ofNullable(StopTypeEnum.findByType(caseStopMsg.getStopType()))
                        .map(StopTypeEnum::getDesc)
                        .orElse(caseStopMsg.getStopType()))
                .caseStopReason(caseStopMsg.getStopReason())
                .build());
    }

    /**
     * 事件类型。
     *
     * @return 事件类型
     */
    @Override
    public String eventType() {
        return AiDecisionEventType.CASE_STOP.getCode();
    }
}
