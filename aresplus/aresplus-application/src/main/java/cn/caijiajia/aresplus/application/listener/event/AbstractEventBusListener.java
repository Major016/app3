package cn.caijiajia.aresplus.application.listener.event;

import com.google.common.eventbus.AsyncEventBus;
import org.springframework.beans.factory.InitializingBean;

import javax.annotation.Resource;

/**
 * AbstractEventBusListener
 * @author shijianpeng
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
