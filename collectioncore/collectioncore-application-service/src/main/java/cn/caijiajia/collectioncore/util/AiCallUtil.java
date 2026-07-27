package cn.caijiajia.collectioncore.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * @author andone1024
 */
@Slf4j
@Component
public class AiCallUtil {

    public static Map<String, String> buildAiCallHeader(String appKey, String appSecret) throws Exception {
        String timestamp = System.currentTimeMillis() + "";
        Map<String, String> headersParams = new HashMap<>();
        headersParams.put("Content-Type", "application/json");
        headersParams.put("timestamp", timestamp);
        headersParams.put("Accept", "application/json");
        if (StringUtils.isNotEmpty(appKey) && StringUtils.isNotEmpty(appSecret)) {
            headersParams.put("appkey", appKey);
            headersParams.put("sign", AESUtil.signature(appKey, appSecret, timestamp));
        }
        return headersParams;
    }

}
