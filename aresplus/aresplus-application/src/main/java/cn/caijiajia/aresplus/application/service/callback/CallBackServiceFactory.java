package cn.caijiajia.aresplus.application.service.callback;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.service.callback.CallBackService;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author xiongzixuan.
 * @date 2021/9/21.
 */
@Component
public class CallBackServiceFactory implements ApplicationContextAware {

    private ApplicationContext applicationContext;

    @Autowired
    private Configs configs;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext=applicationContext;
    }

    public CallBackService getInstance(String interfaceId){
        Map<String, String> callBackBeanNameMapping = configs.getCallBackBeanNameMapping();
        String beanName = callBackBeanNameMapping.get(interfaceId);
        return (CallBackService)applicationContext.getBean(beanName);
    }
}
