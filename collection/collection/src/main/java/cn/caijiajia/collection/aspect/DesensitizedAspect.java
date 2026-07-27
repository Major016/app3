package cn.caijiajia.collection.aspect;

import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.util.DesensitizedUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * @author wp
 * @date 2019/11/19
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@Aspect
public class DesensitizedAspect {

    @Autowired
    private Configs configs;

    @Pointcut("execution(* cn.caijiajia.collection.controller.CustInfoController.*(..))")
    public void deSensitiveResultMethod() {

    }

    @Around("deSensitiveResultMethod()")
    public Object getAndSetApiName(ProceedingJoinPoint pjp) throws Throwable {
        return deSensitive(pjp.proceed());
    }

    private Object deSensitive(Object object) {

        if (object == null) {
            return object;
        }
        try {

            JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(object));

            Map<String, List<String>> desensitizedConf = configs.getDesensitizedConf();

            for (Map.Entry<String, List<String>> entry : desensitizedConf.entrySet()) {
                setTargetVal(entry.getValue(), jsonObject, entry.getKey());
            }
            return JSONObject.toJavaObject(jsonObject, object.getClass());
        } catch (Exception e) {
            return object;
        }
    }

    private void setTargetVal(List<String> paths, JSONObject jsonObject, String type) {

        for (String path : paths) {
            Object val = JSONPath.eval(jsonObject, path);
            if (val != null) {
                if (val instanceof List) {
                    int end = path.lastIndexOf(".");
                    String pre = path.substring(0, end);
                    String suf = path.substring(end, path.length());
                    for (int i = 0; i < ((List) val).size(); i++) {
                        JSONPath.set(jsonObject, pre + "[" + i + "]" + suf, desensitizeValue(((List) val).get(i).toString(), type));
                    }
                } else {
                    JSONPath.set(jsonObject, path, desensitizeValue(val.toString(), type));
                }
            }
        }
    }

    private String desensitizeValue(String origin, String type) {

        switch (type) {

            case "idNo":
                return DesensitizedUtils.desensitizeIdCardNo(origin);
            case "cardNo":
                return DesensitizedUtils.desensitizeBankCard(origin);
            case "name":
                return DesensitizedUtils.desensitizedName(origin);
            case "mobile":
                return DesensitizedUtils.desensitizeMobileNo(origin);
            default:
                return origin;
        }
    }
}
