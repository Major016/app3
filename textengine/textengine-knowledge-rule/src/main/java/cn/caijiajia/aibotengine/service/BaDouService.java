package cn.caijiajia.aibotengine.service;

import cn.caijiajia.aibotengine.config.AiBotConfigs;
import cn.caijiajia.aibotengine.pojo.po.CoreApi;
import cn.caijiajia.aibotengine.pojo.po.CoreField;
import cn.caijiajia.aibotengine.pojo.bo.CustomersystemReponseBO;
import cn.caijiajia.aibotengine.util.InvokeApiClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * 八斗服务
 *
 * @author zengfan
 * @date 2026/04/20
 */
@Service
@Slf4j
public class BaDouService {

    @Resource
    private InvokeApiClient invokeApiClient;

    @Autowired
    private KfAiRobotService kfAiRobotService;

    @Autowired
    private AiBotConfigs aiBotConfigs;

    /**
     * Get ba dou API invoke SDK resp
     *
     * @param badouApiId        Badou API ID
     * @param uid               UID
     * @param requestParameters 请求参数
     * @return {@link Map }<{@link String }, {@link Object }>
     * @throws Exception 例外情况
     */
    public Map<String, Object> getBaDouApiInvokeSdkResp(String badouApiId, String uid, Map<String, String> requestParameters) throws Exception {
        requestParameters.remove("badouChatId");

        Map<String, Object> result = new HashMap<>();
        //根据apiId查badourobot.`core_api`
        CoreApi coreApi = kfAiRobotService.getCoreApiByApiId(badouApiId);
        log.info("BaDouApiInvokeSdkAction,apiId,{},调用八斗API：{}", badouApiId, JSON.toJSONString(coreApi));
        if (coreApi == null || coreApi.getIsDel() == 1 || StringUtils.isEmpty(coreApi.getUrl())) {
            log.warn("BaDouApiInvokeSdkAction,apiId,{},八斗表中没有找到API配置,", badouApiId);
            result.put("error_message", "八斗表中没有找到API配置");
            return result;
        }

        Map<String, String> requestParamMap = new HashMap<>();
        //获取请求参数有默认值的字段
        List<CoreField> coreFields = kfAiRobotService.getCoreFieldsByApiId(coreApi.getId());
        if (CollectionUtils.isEmpty(coreFields)) {
            result.put("error_message", "没有api字段相关配置");
            return result;
        }
        coreFields.stream()
                .filter(item -> StringUtils.isNotEmpty(item.getDefaultName())
                        && "1".equals(item.getType()))
                .forEach(item -> requestParamMap.put(item.getName(), item.getDefaultName()));
        if (MapUtils.isNotEmpty(requestParameters)) {
            requestParamMap.putAll(requestParameters);
        }
        String url = coreApi.getUrl();
        if (url.contains("customersystem")) {
            if (null == uid) {
                log.warn("uid为空");
                result.put("error_message", "调用数禾接口uid不能为空");
                return result;
            }

            String newUrl = url.replace("/ai/users", "/text_robot").replace("{uid}", uid);
            String requestBody = JSON.toJSONString(requestParamMap);
            log.info("BaDouApiInvokeSdkAction,调用customersystem,url,{},加密前请求body,{}", url, requestBody);

            String apiResponseBody = invokeApiClient.invokeApi(newUrl, requestBody, null);
            log.info("BaDouApiInvokeSdkAction,调用customersystem,url,{},加密前请求body,{},响应结果,{}", newUrl, requestBody, apiResponseBody);
            if (StringUtils.isNotEmpty(apiResponseBody)) {
                CustomersystemReponseBO customersystemReponseBO = JSON.parseObject(apiResponseBody, CustomersystemReponseBO.class);
                //将api返回结果中的内容保存在resultMap中，透传到经营计划facts中
                Map<String, Object> returnContent = customersystemReponseBO.getReturnContent();
                if (Objects.nonNull(returnContent)) {
                    //按产品要求，需要遍历returnContent，如果某个字段比如是key1，判断key1对应的值如果是数组，则在returnContent中加入key1Count字段，值对应的是数组长度
                    Map<String, Object> additions = new HashMap<>();
                    for (Map.Entry<String, Object> entry : returnContent.entrySet()) {
                        String key = entry.getKey();
                        Object value = entry.getValue();
                        //value是json数组
                        if (value instanceof JSONArray jsonArray) {
                            additions.put(key + "Count", (double) jsonArray.size());
                        }
                    }
                    returnContent.putAll(additions); // 遍历结束后统一添加
                } else {
                    log.warn("customersystem返回结果为空");
                }
                return returnContent;
            }
        } else {
            //调用八斗自己的api 都是get请求
            StringBuilder buf = new StringBuilder();
            int i = 0;
            for (Map.Entry<String, String> entry : requestParamMap.entrySet()) {
                String key = entry.getKey();
                String value = entry.getValue();
                if (i != 0) {
                    buf.append("&");
                }
                buf.append(key).append("=").append(URLEncoder.encode(value, StandardCharsets.UTF_8).replaceAll("\\+", "%20"));
                i++;
            }
            url = url + "?" + buf;
            url = replaceBadouUrl(url);
            String apiResponseBody = invokeApiClient.invokeApi(url, null, null);
            log.info("BaDouApiInvokeSdkAction,调用八斗API,url,{},响应结果,{}", url, apiResponseBody);
            if (StringUtils.isNotEmpty(apiResponseBody)) {
                String responseData = JSON.parseObject(apiResponseBody).getString("returnContent");
                if (StringUtils.isNotEmpty(responseData)) {
                    return JSON.parseObject(responseData, new TypeReference<>() {});
                }
            }
        }
        return result;

    }

    /**
     * 替换Badou URL。
     *
     * @param url 网址
     * @return {@link String }
     */
    private String replaceBadouUrl(String url) {
        if (MapUtils.isEmpty(aiBotConfigs.getBadouAPIReplacement())) {
            return url;
        }
        for (Map.Entry<String, String> entry : aiBotConfigs.getBadouAPIReplacement().entrySet()) {
            url = url.replace(entry.getKey(), entry.getValue());
        }
        return url;
    }

}
