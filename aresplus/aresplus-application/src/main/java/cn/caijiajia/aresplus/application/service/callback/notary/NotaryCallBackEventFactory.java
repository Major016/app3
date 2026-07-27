package cn.caijiajia.aresplus.application.service.callback.notary;

import cn.caijiajia.aresplus.dto.enums.notary.NotaryCallBackEventEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/**
 * @author admin
 */
@Component
public class NotaryCallBackEventFactory implements ApplicationContextAware {

    private ApplicationContext applicationContext;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext=applicationContext;
    }

    public NotaryCallBackEvent getInstance(String messageBody){
        JSONObject jsonObject = JSON.parseObject(messageBody);
        String eventType = jsonObject.getString("eventType");
        NotaryCallBackEventEnum eventEnum = NotaryCallBackEventEnum.valueOf(eventType);
        return (NotaryCallBackEvent)applicationContext.getBean(eventEnum.getBeanName());
    }

}
