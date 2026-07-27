package cn.fintecher.fplms.service.aspect;

import cn.caijiajia.logmonitor.logger.MetricsLogger;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.constant.Constant;
import cn.fintecher.fplms.service.utils.PrivacyUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;

/**
 * The type Sensitive data aspect.
 */
@Aspect
@Component
@Order(2)
@Slf4j
public class SensitiveDataAspect {

    @Autowired
    private Configs configs;

    @Autowired
    private SwitchConfigs switchConfigs;

    /**
     * Do sensitive result method.
     */
    @Pointcut("execution(* cn.fintecher.fplms.service.web.*.*(..))")
    public void doSensitiveResultMethod() {

    }

    /**
     * Do sensitive object.
     *
     * @param pjp the pjp
     * @return the object
     * @throws Throwable the throwable
     */
    @Around("doSensitiveResultMethod()")
    public Object doSensitive(ProceedingJoinPoint pjp) throws Throwable {
        Object object = pjp.proceed();
        if (object == null) {
            return object;
        }
        try {
            if(switchConfigs.getAresSensitiveSwitch()==0){
                return object;
            }

            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
            String url = request.getRequestURI();

            //过滤url
            boolean  bool = configs.getSensitiveUrl().stream().anyMatch(msg-> StringUtils.contains(url, msg));

//            log.info("doSensitiveResultMethod:{}",url);
            if(bool){
                return object;
            }

            String msg = JSON.toJSONString(object);
            Matcher matcher = PrivacyUtil.PHONE_PATTERN.matcher(msg);
            while (matcher.find()) {
                Map<String, Object> jsonMap = new HashMap<>();
                jsonMap.put("url",url);
                jsonMap.put("number",1);
                MetricsLogger.logJson(Constant.ARES_SENSITIVE_METRIC_KEY, jsonMap);
                log.warn("请求地址:{}的结果体中匹配到了敏感数据",url);
                break;
            }
           return object;
        } catch (Exception e) {
            log.warn("doSensitive Exception",e);
            return object;
        }
    }

}
