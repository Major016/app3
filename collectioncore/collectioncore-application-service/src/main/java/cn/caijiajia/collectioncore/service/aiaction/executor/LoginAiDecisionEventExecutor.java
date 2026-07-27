package cn.caijiajia.collectioncore.service.aiaction.executor;

import cn.caijiajia.collectioncore.domain.bo.aiaction.LoginEventDetail;
import cn.caijiajia.collectioncore.domain.bo.aiaction.LoginEventMsg;
import cn.caijiajia.collectioncore.domain.enums.aiaction.AiDecisionEventType;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.EventExecuteRecord;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 登录事件执行器
 *
 * @author yaosongbing
 **/
@Service
public class LoginAiDecisionEventExecutor extends AbstractAiDecisionEventExecutor {

    /**
     * 执行登录事件的具体处理逻辑。
     *
     * @param eventExecuteRecord 事件执行记录
     * @return 登录事件详情
     */
    @Override
    protected void doExecute(EventExecuteRecord eventExecuteRecord) {
        LoginEventMsg loginEventMsg = JSON.parseObject(eventExecuteRecord.getEventJson(), LoginEventMsg.class);
        if (Objects.isNull(loginEventMsg)) {
            throw new CjjServerException(10001, "登录事件参数为空");
        }
        String uid = StringUtils.defaultIfBlank(loginEventMsg.getUid(), eventExecuteRecord.getUid());
        if (StringUtils.isBlank(uid)) {
            throw new CjjServerException(10001, "登录事件uid为空");
        }

        aiDecisionOnEventService.handleExecuteEventSuccess(eventExecuteRecord, LoginEventDetail.builder()
                .loginDateTime(eventExecuteRecord.getEventTime())
                .loginChannel(loginEventMsg.getRequestChannel())
                .build());
    }

    /**
     * 事件类型。
     *
     * @return 事件类型
     */
    @Override
    public String eventType() {
        return AiDecisionEventType.LOGIN.getCode();
    }
}
