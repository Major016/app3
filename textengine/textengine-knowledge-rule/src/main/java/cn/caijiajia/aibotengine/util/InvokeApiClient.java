package cn.caijiajia.aibotengine.util;

import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * 调用API客户端
 *
 * @author liuxiang2640
 * @date 2025/4/28
 * description: 调用API客户端
 */
@Slf4j
@Component
public class InvokeApiClient {

    private static final OkHttpClient okHttpClient = new OkHttpClient.Builder()
            .connectionPool(new ConnectionPool(100, 5, TimeUnit.MINUTES))
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .build();

    /**
     * 调用api接口,添加补偿机制，失败补偿三次
     *
     * @param url     接口地址
     * @param body    请求参数实体
     * @param headers 请求头实体
     * @return 响应报文
     * @throws Exception 例外情况
     */
    @Retryable(value = Exception.class, maxAttempts = 4, backoff = @Backoff(delay = 1000, multiplier = 1), recover = "compensateRecover", listeners = {"retryLister"})
    public String invokeApi(String url, String body, Headers headers) throws Exception {
        log.info("接口请求url:{}", url);
        Request.Builder request = new Request.Builder()
                .url(url);
        if (headers != null) {
            request.headers(headers);
        }
        if (StringUtils.isNotBlank(body)) {
            log.info("接口请求参数:{}", body);
            request.post(RequestBody.create(MediaType.parse("application/json;charset=utf-8"), body));
        }
        Response response = okHttpClient.newCall(request.build()).execute();
        if (!response.isSuccessful()) {
            throw new RuntimeException(url + "http状态码非200");
        }
        if (Objects.nonNull(response.body())) {
            return response.body().string();
        }
        log.warn("接口url->{};请求body->{};接口响应body为空", url, body);
        return null;

    }

    /**
     * 循环权限体系相关接口兜底函数
     *
     * @param e    异常
     * @param url  接口地址
     * @param body 请求参数
     * @return null 兜底值
     */
    @Recover
    public String compensateRecover(Exception e, String url, String body) {
        log.warn("补偿三次后仍失败触发兜底；接口地址url:{};请求体参数:{};", url, body, e);
        return null;
    }
}
