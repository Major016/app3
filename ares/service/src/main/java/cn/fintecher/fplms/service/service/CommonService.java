package cn.fintecher.fplms.service.service;

import cn.caijiajia.callassist.domain.exceptions.ErrorResponseConstant;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.constant.Constant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.lang.reflect.Method;
import java.util.*;

/**
 * @Author: qijigui
 * @Date: 2018-09-27 10:36
 * @Description:
 */
@Slf4j
@Service("commonService")
public class CommonService {

    @Resource
    private Configs config;

    /**
     * 根据fieldName获取配置信息
     *
     * @param fieldName 属性名称
     * @return Object obj
     */
    public Object getConfig(String fieldName) {
        boolean hasFieldName = Arrays.stream(Configs.class.getDeclaredFields()).anyMatch(field -> field.getName().equals(fieldName));
        if (hasFieldName) {
            Method method;
            try {
                method = Configs.class.getMethod(this.assembleGetMethodName(fieldName));
                return method.invoke(this.config);
            } catch (Exception e) {
                log.error("invoke error,fieldName:{}", fieldName, e);
                throw new CjjServerException(ErrorResponseConstant.CONFIG_KEY_EXCEPTION_CODE, String.format(ErrorResponseConstant.CONFIG_KEY_EXCEPTION_MSG, fieldName));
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
            return Constant.GET + fieldName;
        }
        return Constant.GET + fieldName.substring(0, 1).toUpperCase() + fieldName.substring(1);
    }

}
