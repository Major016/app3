package cn.caijiajia.collectioncore.service.aicall;

import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.reflect.Method;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/8/11 15:13
 */
@Slf4j
@Service
public class CommonService {

    @Autowired
    private Configs config;

    public String getConfig(String key){
        Class clazz=config.getClass();
        Method method=null;
        try {
            method=clazz.getMethod(formMethod(key));
            return JSONObject.toJSONString(method.invoke(config));
        } catch (Exception e) {
            throw new CjjServerException(ErrorResponseConstant.CONFIG_KEY_EXCEPTION_CODE, String.format(ErrorResponseConstant.CONFIG_KEY_EXCEPTION_MSG,key));
        }
    }


    /**
     * 按照方法实际返回类型返回配置值，不做 JSON 序列化
     *
     * @param key 配置字段名（驼峰）
     * @return 配置原始值
     */
    public Object getConfigValue(String key) {
        Class clazz = config.getClass();
        try {
            Method method = clazz.getMethod(formMethod(key));
            return method.invoke(config);
        } catch (Exception e) {
            throw new CjjServerException(ErrorResponseConstant.CONFIG_KEY_EXCEPTION_CODE, String.format(ErrorResponseConstant.CONFIG_KEY_EXCEPTION_MSG, key));
        }
    }

    //驼峰命名法获取属性的get方法
    public String formMethod(String key){
        return "get"+key.substring(0, 1).toUpperCase() + key.substring(1);
    }


}
