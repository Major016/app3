package cn.fintecher.fplms.service.listener.event;

import com.google.common.eventbus.AsyncEventBus;
import org.springframework.beans.factory.InitializingBean;

import javax.annotation.Resource;

/**
 * The type Abstract event bus listener.
 */
public abstract class AbstractEventBusListener implements InitializingBean {

    @Resource
    private AsyncEventBus asyncEventBus;

    /**
     * 注册异步任务
     */
    @Override
    public void afterPropertiesSet() {
        asyncEventBus.register(this);
    }

}
