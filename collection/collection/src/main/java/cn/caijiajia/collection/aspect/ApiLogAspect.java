package cn.caijiajia.collection.aspect;

import cn.caijiajia.autoaudit.common.req.GetItemValueReq;
import cn.caijiajia.collection.configuration.ApiLogConf;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.domain.ApiLog;
import cn.caijiajia.collection.producer.ApiLogProducer;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author changyong
 * @date 2020/10/30 | 3:46 下午
 * @Description:
 */
@Slf4j
@Aspect
@Component
public class ApiLogAspect {

    @Autowired
    private Configs configs;
    @Autowired
    private ApiLogProducer apiLogProducer;

    @Pointcut("execution(* cn.caijiajia.collection.controller.DataHubController.*(..))")
    public void deSensitiveResultMethod() {

    }

    @Around("deSensitiveResultMethod()")
    public Object processApiShield(ProceedingJoinPoint pjp) throws Throwable {

        // 执行完方法的返回值
        Object result = pjp.proceed();
        try {
            ApiLogConf apiLogConf = configs.getApiLogConf();

            // 记录日志
            if (apiLogConf.getDatahub_api_log_flag() != null && apiLogConf.getDatahub_api_log_flag() == 1) {
                HttpServletRequest httpServletRequest = ((ServletRequestAttributes) Objects.requireNonNull(RequestContextHolder.getRequestAttributes())).getRequest();
                Map<String, String[]> parameterMap = httpServletRequest.getParameterMap();
                String requestURI = httpServletRequest.getRequestURI();
                String requester = ParameterThreadLocal.getRequester();

                // 调用方法的参数
                Object[] args = pjp.getArgs();
                // 调用的方法名
                String method = pjp.getSignature().getName();
                if (CollectionUtils.isNotEmpty(apiLogConf.getApiLogMethodListConf()) && apiLogConf.getApiLogMethodListConf().contains(method)) {
                    String uid = ParameterThreadLocal.getUid();

                    if (StringUtils.isEmpty(uid)) {
                        try {
                            uid = (String) args[0];
                        } catch (Exception e) {
                        }
                    }
                    if (StringUtils.isEmpty(uid)) {
                        try {
                            List<JSONObject> inputItemReqList = (List<JSONObject>) args[0];
                            GetItemValueReq getItemValueReq = GetItemValueReq.builder().inputItemReqList(inputItemReqList).build();
                            getItemValueReq.initReq();
                            uid = getItemValueReq.getUid();
                        } catch (Exception e) {
                            try {
                                log.warn("输入项获取异常：{}", args[0], e);
                            }catch (Exception e1) {
                            }
                        }
                    }
                    apiLogProducer.sendApiLogData(ApiLog.builder()
                            .api(requestURI)
                            .httpParam(JSONObject.toJSONString(parameterMap))
                            .requester(requester)
                            .uid(uid)
                            .clazz("DataHubController")
                            .method(method)
                            .argsContent(JSONObject.toJSONString(args))
                            .resContent(JSONObject.toJSONString(result))
                            .build());
                }

            }
        } catch (Exception e) {
            log.warn("输入项埋点日志记录异常：{}", result, e);
        }

        return result;
    }

}
