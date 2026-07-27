package cn.caijiajia.themis.application.service.system;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import cn.caijiajia.themis.infrastructure.config.Configs;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * @author shijianpeng
 */
@Slf4j
@Service
public class ConstantService {
    @Resource
    private Configs configs;

    /**
     * 根据fieldName获取配置信息
     *
     * @param fieldName 属性名称
     * @return Object obj
     */
    public Object getConfig(String fieldName) {
        // 判断是否存在该属性
        boolean hasFieldName = Arrays.stream(Configs.class.getDeclaredFields()).anyMatch(field -> field.getName().equals(fieldName));
        if (hasFieldName) {
            Method method;
            try {
                // 获取get方法
                method = Configs.class.getMethod(this.assembleGetMethodName(fieldName));
                // 调用get方法
                return method.invoke(configs);
            } catch (Exception e) {
                log.error("invoke error,fieldName:{}", fieldName, e);
                throw new CjjServerException(ResponseCode.CONFIG_KEY_EXCEPTION_MSG.getCode(), String.format(ResponseCode.CONFIG_KEY_EXCEPTION_MSG.getMsg(), fieldName));
            }
        }
        return null;
    }

    /**
     * 组装Get方法名称
     *
     * @param fieldName fieldName
     * @return String
     */
    public String assembleGetMethodName(String fieldName) {
        if (fieldName.length() == 1) {
            return Constants.GET + fieldName;
        }
        return Constants.GET + fieldName.substring(0, 1).toUpperCase() + fieldName.substring(1);
    }

}
