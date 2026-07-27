package cn.caijiajia.collectioncore.service.workphone;

import cn.caijiajia.collectioncore.domain.enums.CompletionCallRecordStrategyEnum;
import cn.caijiajia.collectioncore.service.workphone.strategy.CompletionCallRecordStrategy;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import static cn.caijiajia.collectioncore.domain.enums.CompletionCallRecordStrategyEnum.BY_CALL_ID;
import static cn.caijiajia.collectioncore.domain.enums.CompletionCallRecordStrategyEnum.BY_DATE;

/**
 * @author xiongzixuan.
 * @date 2021/9/25.
 */
@Component
public class CompletionCallRecordStrategyFactory implements ApplicationContextAware {

    private ApplicationContext applicationContext;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }


    public CompletionCallRecordStrategy getInstance(CompletionCallRecordStrategyEnum strategyEnum) {
        switch (strategyEnum) {
            case BY_CALL_ID:
                return (CompletionCallRecordStrategy) applicationContext.getBean(BY_CALL_ID.getBeanName());
            case BY_DATE:
                return (CompletionCallRecordStrategy) applicationContext.getBean(BY_DATE.getBeanName());
            default:
                return null;
        }
    }

    public String getExecuteData(CompletionCallRecordStrategyEnum strategyEnum, String[] externalDatas) {
        switch (strategyEnum) {
            case BY_CALL_ID:
                return externalDatas.length == 2 ? externalDatas[1] : null;
            case BY_DATE:
                return externalDatas.length == 2 ? externalDatas[1] : externalDatas.length == 3 ? externalDatas[1] + "," + externalDatas[2] :
                        externalDatas.length == 4 ? externalDatas[1] + "," + externalDatas[2] + "," + externalDatas[3] : null;
            default:
                return null;
        }
    }
}
