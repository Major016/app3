package cn.caijiajia.collection.interceptor;
import cn.caijiajia.collection.configuration.Configs;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.Set;


/**
 * @Author: yanghw
 * @Date: 2019/7/10
 * @Description:响应过滤
 */
@Aspect
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@Slf4j
public class FieldInterceptor {

    @Autowired
    private Configs configs;


    @Around("(execution(* cn.caijiajia.collection.controller.CustInfoController.*(..))) ")
    public Object fieldFilter(ProceedingJoinPoint jp) throws Throwable {
        Object originResult = jp.proceed();
        try {
            String filterKey = jp.getSignature().getDeclaringTypeName() +
                    "." + jp.getSignature().getName();
            if(originResult != null && !(originResult instanceof String)  && !(originResult instanceof Integer)){
                Class<?> resultClass = originResult.getClass();
                if (originResult instanceof List || originResult instanceof Set) {
                    originResult = JSON.parseArray(JSON.toJSONString(originResult));
                } else {
                    originResult = JSON.parseObject(JSON.toJSONString(originResult));
                }
                modifyFieldValue(originResult,filterKey);
                originResult = JSONObject.parseObject(JSON.toJSONString(originResult),resultClass);
            }
        } catch (Exception e) {
            log.warn("credit_mgr field filter error,e:", e);
        }
        return originResult;
    }

    private void modifyFieldValue(Object originResult,String filterKey) {

        if (originResult == null) {
            return;
        }
        if (originResult instanceof JSONArray) {
            JSONArray array = (JSONArray) originResult;
            for (Object ele : array) {
                if (ele instanceof JSONObject) {
                    modifyFieldValue(ele,filterKey);
                }
            }

        }

        if (originResult instanceof JSONObject) {
            Map<String, Object> params = (JSONObject) originResult;
            for (Map.Entry<String, Object> entry : params.entrySet()) {
                String key = entry.getKey();
                Object value = entry.getValue();
                if (value == null) {
                    continue;
                }
                if (value instanceof JSONObject || value instanceof JSONArray) {
                    modifyFieldValue(value,filterKey);
                } else {
                    Map<String, List<String>> fieldsConfig = configs.getFieldConfigs();
                    String strVal = String.valueOf(value);
                    if (StringUtils.isBlank(strVal) || strVal.contains("*")) {
                        continue;
                    }

                    if (fieldsConfig.get("name") != null && (fieldsConfig.get("name")).contains(key) ||
                            fieldsConfig.get("custName") != null && (fieldsConfig.get("custName")).contains(key)) {
                        entry.setValue(StringUtils.isNotBlank(strVal) ? strVal.substring(0, 1) + "**" : strVal);
                        continue;
                    }

                    if (fieldsConfig.get("cardNo") != null && (fieldsConfig.get("cardNo")).contains(key) ||
                            fieldsConfig.get("idNo") != null && (fieldsConfig.get("idNo")).contains(key) ||
                            fieldsConfig.get("identificationNo") != null && (fieldsConfig.get("identificationNo")).contains(key)) {
                        entry.setValue(StringUtils.isNotBlank(strVal) ? strVal.substring(0, 4) + "**** *****" +
                                strVal.substring(strVal.length() - 4) : strVal);
                        continue;
                    }

                    if (fieldsConfig.get("mobile") != null && (fieldsConfig.get("mobile")).contains(key)) {
                        entry.setValue(StringUtils.isNotBlank(strVal) ? strVal.substring(0, 3) + "****" +
                                strVal.substring(strVal.length() - 4) : strVal);
                        continue;
                    }

                    if (fieldsConfig.get("address") != null && (fieldsConfig.get("address")).contains(key) ||
                            fieldsConfig.get("identAddress") != null && (fieldsConfig.get("identAddress")).contains(key) ||
                            fieldsConfig.get("identAdr") != null && (fieldsConfig.get("identAdr")).contains(key) ||
                            fieldsConfig.get("lastLbsAdr") != null && (fieldsConfig.get("lastLbsAdr")).contains(key) ||
                            fieldsConfig.get("applyLbsAddr") != null && (fieldsConfig.get("applyLbsAddr")).contains(key)) {
                        if(StringUtils.isNotBlank(strVal)){
                            char[] chars = strVal.toCharArray();
                            for(int i = 0 ;i < chars.length; i++){
                                if(i%2== 0){
                                    chars[i] = '*';
                                }
                            }
                            entry.setValue(chars);
                            continue;
                        }
                    }
                }
            }
        }
    }

}