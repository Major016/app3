package cn.caijiajia.collection.interceptor;
import cn.caijiajia.collection.configuration.Configs;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Set;


/**
 * @Author:
 * @Date: 2021/4/22
 * @Description:请求日志打印
 */
@Aspect
@Component
@Slf4j
public class DelegatorInterceptor {

    @Autowired
    private Configs configs;


    @Around("(execution(* cn.caijiajia.collection.delegator.TencentDelegator.*(..))) || (execution(* cn.caijiajia.collection.delegator.MSDelegator.*(..)))" +
            "|| (execution(* cn.caijiajia.collection.delegator.JiuSiAIDelegator.*(..))) ")
    public Object logPrint(ProceedingJoinPoint jp) throws Throwable {
        Object originResult = jp.proceed();
        if ("1".equals(configs.getOutsourceLogSwitch())) {
            try {
                Object[] args = jp.getArgs();
                String name = jp.getTarget().getClass().getName();
                MethodSignature methodSignature = (MethodSignature) jp.getSignature();
                Method targetMethod = methodSignature.getMethod();
                log.info("调用外部接口，-类名是：{} -方法名是：{} -参数是:{} -返回结果是:{}", name, targetMethod.getName(), JSON.toJSONString(args), JSON.toJSONString(originResult));

            } catch (Exception e) {
                log.warn("腾讯云和马上接口调用拦截日志异常", e);
            }
        }
        return originResult;
    }

    @Around("(execution(* cn.caijiajia.collection.delegator.LoanDelegator.*(..)))")
    public Object callLoanLog(ProceedingJoinPoint jp)throws Throwable{
        Object originResult = jp.proceed();
        try {
            if ("1".equals(configs.getOutsourceLogSwitch())) {
                String api=jp.getTarget().getClass().getName()+"."+jp.getSignature().getName();
                Object[] args = jp.getArgs();
                log.info("调用loan,api:{},请求参数:{},响应结果:{}",api,JSON.toJSONString(args),JSON.toJSONString(originResult));
            }
        } catch (Exception e) {
            log.warn("print loan log error",e);
        }
        return originResult;
    }

}