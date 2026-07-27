package cn.caijiajia.collectioncore.service.callback.workphone;


import cn.caijiajia.collectioncore.domain.enums.WorkPhoneCallBackEventEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.BeansException;

import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;


@Component
public class WorkPhoneCallBackEventFactory implements ApplicationContextAware {

    private ApplicationContext applicationContext;


    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext=applicationContext;
    }

    public WorkPhoneCallBackEvent getInstance(String messageBody){
        JSONObject jsonObject = JSON.parseObject(messageBody);
        String eventType = jsonObject.getString("type");
        WorkPhoneCallBackEventEnum EventEnum = WorkPhoneCallBackEventEnum.valueOf(eventType);
        return (WorkPhoneCallBackEvent)applicationContext.getBean(EventEnum.getBeanName());
    }
}