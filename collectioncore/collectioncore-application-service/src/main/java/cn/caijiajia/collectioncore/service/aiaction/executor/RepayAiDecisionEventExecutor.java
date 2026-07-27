package cn.caijiajia.collectioncore.service.aiaction.executor;

import cn.caijiajia.collectioncore.domain.bo.aiaction.RePayEventDetail;
import cn.caijiajia.collectioncore.domain.bo.aiaction.RepayEventMsg;
import cn.caijiajia.collectioncore.domain.enums.aiaction.AiDecisionEventType;
import cn.caijiajia.collectioncore.domain.enums.aiaction.RepayWayType;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.EventExecuteRecord;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

/**
 * 用户还款事件执行器
 *
 * @author yaosongbing
 **/
@Service
public class RepayAiDecisionEventExecutor extends AbstractAiDecisionEventExecutor {

    private final static String REPAY_STATUS_FAILURE = "FAILURE";


    /**
     * 执行用户还款事件的具体处理逻辑。
     *
     * @param eventExecuteRecord 事件执行记录
     * @return 事件详情
     */
    @Override
    protected void doExecute(EventExecuteRecord eventExecuteRecord) {
        RepayEventMsg repayEventMsg = JSON.parseObject(eventExecuteRecord.getEventJson(), RepayEventMsg.class);
        if (Objects.isNull(repayEventMsg)) {
            throw new CjjServerException(10001, "还款事件参数为空");
        }

        String failReason = StringUtils.EMPTY;

        if (REPAY_STATUS_FAILURE.equalsIgnoreCase(repayEventMsg.getStatus())) {
            failReason = repayEventMsg.getMessage();
        }

        String repayWay = Optional.ofNullable(RepayWayType.ofByName(repayEventMsg.getRepayWay()))
                .map(RepayWayType::getDesc).orElse(repayEventMsg.getRepayWay());

        aiDecisionOnEventService.handleExecuteEventSuccess(eventExecuteRecord, RePayEventDetail.builder()
                .failReason(failReason)
                .repayDateTime(eventExecuteRecord.getEventTime())
                .repayAmount(repayEventMsg.getSuccessAmount())
                .repayWay(repayWay)
                .repayStatus(repayEventMsg.getStatus())
                .build());


    }

    /**
     * 事件类型。
     *
     * @return 事件类型
     */
    @Override
    public String eventType() {
        return AiDecisionEventType.USR_RPY.getCode();
    }
}
