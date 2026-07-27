package cn.caijiajia.collectioncore.service.workphone;

import cn.caijiajia.collectioncore.domain.enums.CompletionMsgRecordStrategyEnum;
import cn.caijiajia.collectioncore.service.workphone.strategy.CompletionMsgRecordStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class WorkPhoneMsgRecordService {

    @Autowired
    private CompletionMsgRecordStrategyFactory completionMsgRecordStrategyFactory;

    /**
     * 补偿短信流水(补偿15分钟之前的)
     */
    public void completionCallRecord(){
        // 获取补偿策略
        CompletionMsgRecordStrategyEnum strategyEnum = CompletionMsgRecordStrategyEnum.valueOf("BY_TASK_ID_15");
        CompletionMsgRecordStrategy strategy = completionMsgRecordStrategyFactory.getInstance(strategyEnum);
        // 执行补偿
        strategy.execute();
    }
    /**
     * 补偿短信流水(补偿24小时之前的)
     */
    public void completionWorkPhone(){
        // 获取补偿策略
        CompletionMsgRecordStrategyEnum strategyEnum = CompletionMsgRecordStrategyEnum.valueOf("BY_TASK_ID_24");
        CompletionMsgRecordStrategy strategy = completionMsgRecordStrategyFactory.getInstance(strategyEnum);
        // 执行补偿
        strategy.execute();
    }
}
