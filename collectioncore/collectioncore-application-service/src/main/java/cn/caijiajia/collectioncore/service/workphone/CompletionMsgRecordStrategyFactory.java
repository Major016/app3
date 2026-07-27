package cn.caijiajia.collectioncore.service.workphone;

import cn.caijiajia.collectioncore.domain.enums.CompletionMsgRecordStrategyEnum;
import cn.caijiajia.collectioncore.service.workphone.strategy.CompletionMsgRecordStrategy;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import static cn.caijiajia.collectioncore.domain.enums.CompletionMsgRecordStrategyEnum.BY_TASK_ID_15;
import static cn.caijiajia.collectioncore.domain.enums.CompletionMsgRecordStrategyEnum.BY_TASK_ID_24;



@Component
public class CompletionMsgRecordStrategyFactory implements ApplicationContextAware {

    private ApplicationContext applicationContext;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

    public CompletionMsgRecordStrategy getInstance(CompletionMsgRecordStrategyEnum strategyEnum){
        switch (strategyEnum) {
            case BY_TASK_ID_15:
                return (CompletionMsgRecordStrategy) applicationContext.getBean(BY_TASK_ID_15.getBeanName());
            case BY_TASK_ID_24:
                return (CompletionMsgRecordStrategy) applicationContext.getBean(BY_TASK_ID_24.getBeanName());
            default:
                return null;
        }
    }
}
