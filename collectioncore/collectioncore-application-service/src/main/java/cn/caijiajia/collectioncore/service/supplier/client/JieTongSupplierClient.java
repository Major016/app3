package cn.caijiajia.collectioncore.service.supplier.client;

import cn.caijiajia.accountbalance.common.util.MD5Util;
import cn.caijiajia.collectioncore.common.req.AgentsAiCallTask;
import cn.caijiajia.collectioncore.common.req.AgentsAiCallTaskPushRequest;
import cn.caijiajia.collectioncore.common.req.AiCallBatchPushRequest;
import cn.caijiajia.collectioncore.common.req.AiCallQueryResultRequest;
import cn.caijiajia.collectioncore.common.req.AiCallSendGetwayRequest;
import cn.caijiajia.collectioncore.common.resp.AiCallCancelResp;
import cn.caijiajia.collectioncore.common.resp.AiCallQueryResultResp;
import cn.caijiajia.collectioncore.common.resp.AiCallSendGetWayResp;
import cn.caijiajia.collectioncore.common.resp.AiCallTaskPushResp;
import cn.caijiajia.collectioncore.common.resp.NluIdentifyResponse;
import cn.caijiajia.collectioncore.common.vo.CancelRequest;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.bo.AiCallTaskPushConfigBo;
import cn.caijiajia.collectioncore.domain.bo.AiCallConfig;
import cn.caijiajia.collectioncore.domain.bo.JieTongNluInterfaceConfig;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AgentsAiCallTaskPushLog;
import cn.caijiajia.collectioncore.util.AESUtil;
import cn.caijiajia.collectioncore.util.AiCallUtil;
import cn.caijiajia.collectioncore.util.HttpClientUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Headers;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.http.client.config.RequestConfig;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 捷通HTTP接口客户端
 *
 * @author liuxiang2640
 * @date 2023/12/6
 */
@Component
@Slf4j
public class JieTongSupplierClient {
    @Resource
    private Configs config;

    /**
     * 捷通外呼任务推送接口
     *
     * @param url                      接口地址
     * @param body                     请求实体
     * @param appKey                   appKey
     * @param appSecret                appSecret
     * @param pushInterFaceReadTimeOut 接口超时时间
     * @return 响应消息
     */
    public AiCallTaskPushResp push(String url, String body, String appKey, String appSecret, Integer pushInterFaceReadTimeOut) {
        AiCallTaskPushResp aiCallTaskPushResp = null;
        try {
            aiCallTaskPushResp = HttpClientUtil.httpPost(url, body,
                    AiCallUtil.buildAiCallHeader(appKey, appSecret),
                    AiCallTaskPushResp.class,
                    RequestConfig.custom()
                            .setSocketTimeout(pushInterFaceReadTimeOut)
                            .setConnectTimeout(2000)
                            .build());
        } catch (Exception e) {
            log.error("url:{};push fail", url, e);
        }
        return aiCallTaskPushResp;
    }

    /**
     * AI本地化二期批量推送接口
     *
     * @param pushList               推送列表
     * @param aiCallTaskPushConfigBo 推送配置
     * @return 推送接口响应
     */
    public AiCallTaskPushResp pushAiCallSupplier(List<AiCallSendGetwayRequest> pushList, AiCallTaskPushConfigBo aiCallTaskPushConfigBo) {
        AiCallBatchPushRequest aiCallBatchPushRequest = new AiCallBatchPushRequest();
        aiCallBatchPushRequest.setCallList(pushList);
        String body = JSON.toJSONString(aiCallBatchPushRequest);
        log.info("本地化二期ai外呼任务批量推送供应商请求参数:{}", body);
        AiCallTaskPushResp aiCallTaskPushResp = this.push(aiCallTaskPushConfigBo.getPushUrl(), body, aiCallTaskPushConfigBo.getAppKey(), aiCallTaskPushConfigBo.getAppSecret(), aiCallTaskPushConfigBo.getPushInterFaceReadTimeOut());
        log.info("本地化二期ai外呼任务批量推送供应商,供应商响应参数:{}", JSON.toJSONString(aiCallTaskPushResp));
        return aiCallTaskPushResp;
    }

    /**
     * AI本地化三期捷通坐席AI外呼批量推送接口
     *
     * @param channelTemplateCode    外呼模板
     * @param pushRequest            请求参数
     * @param needToPushList         需要推送的记录
     * @param aiCallTaskPushConfigBo 推送配置
     * @return 推送接口响应
     */
    public AiCallTaskPushResp pushAgentsAiCallTask(String channelTemplateCode, AgentsAiCallTaskPushRequest pushRequest, List<AgentsAiCallTaskPushLog> needToPushList, AiCallTaskPushConfigBo aiCallTaskPushConfigBo) {

        List<AgentsAiCallTask.AgentsAiCallTaskDetail> aiCallTaskDetails = needToPushList.stream().map(pushLog ->
                AgentsAiCallTask.AgentsAiCallTaskDetail.builder()
                        .bizSerial(pushLog.getBizSerial())
                        .templateCode(channelTemplateCode)
                        .uid(pushLog.getUid())
                        .mobile(AESUtil.AESEncode(pushLog.getMobile(), aiCallTaskPushConfigBo.getAesPwd()))
                        .name(pushLog.getName())
                        .properties(JSON.parseObject(pushLog.getParam(), Map.class))
                        .outbondTarget(config.getOutboundObject().get(pushLog.getOutboundObject()))
                        .caseNumber(pushLog.getCaseNumber())
                        .contId(pushLog.getContId()).build()
        ).collect(Collectors.toList());

        AgentsAiCallTask agentsAiCallTask = AgentsAiCallTask.builder()
                .batchNo(pushRequest.getBatchNo())
                .staffNo(pushRequest.getStaffNo())
                .concurrencyNum(pushRequest.getConcurrencyNum())
                .callList(aiCallTaskDetails).build();

        String body = JSON.toJSONString(agentsAiCallTask);
        log.info("本地化三期经办ai外呼任务批量推送供应商请求参数:{}", body);
        AiCallTaskPushResp aiCallTaskPushResp = this.push(aiCallTaskPushConfigBo.getAgentAiTaskPushUrl(), body, aiCallTaskPushConfigBo.getAppKey(), aiCallTaskPushConfigBo.getAppSecret(), aiCallTaskPushConfigBo.getReadTimeOutOfAgentAiTaskPush());
        log.info("本地化三期经办ai外呼任务批量推送供应商,供应商响应参数:{}", JSON.toJSONString(aiCallTaskPushResp));
        return aiCallTaskPushResp;
    }

    /**
     * 调用捷通nlu接口，失败后再重试3次（默认）
     *
     * @param nluSid  nlu模型会话id
     * @param content 识别内容
     * @param nluCode 模型code
     * @return 识别响应结果
     */
    @Retryable(value = Exception.class, maxAttempts = 4
            , backoff = @Backoff(delay = 1000, multiplier = 1), recover = "nluRecover", listeners = {"jieTongNluRetryLister"})
    public NluIdentifyResponse nluIdentify(String nluSid, String content, String nluCode) throws IOException {
        OkHttpClient okHttpClient = new OkHttpClient().newBuilder()
                .readTimeout(5000, TimeUnit.MILLISECONDS)
                .build();
        JieTongNluInterfaceConfig nluInterfaceConfig = config.getNluInterfaceConfig();
        Map<String, String> header = buildNluHeader(nluSid, nluCode,nluInterfaceConfig.getCandnum(),nluInterfaceConfig.getScene_candnum());
        String url = nluInterfaceConfig.getUrl();
        log.info("捷通nlu接口url:{};请求header:{},请求body:{}", url, JSON.toJSONString(header), content);
        NluIdentifyResponse nluIdentifyResponse = null;

        Request request = new Request.Builder()
                .url(url)
                .headers(setHeaders(header))
                .post(RequestBody.create(MediaType.parse("application/json;charset=utf-8"), content))
                .build();
        Response response = okHttpClient.newCall(request).execute();
        log.info("捷通nlu请求response,{}", JSON.toJSONString(response));
        if (!response.isSuccessful()) {
            throw new RuntimeException("接口http状态码非200");
        }
        if (Objects.nonNull(response.body())) {
            String responseBody = response.body().string();
            log.info("response body:{}", responseBody);
            nluIdentifyResponse = JSON.parseObject(responseBody, NluIdentifyResponse.class);
        }
        return nluIdentifyResponse;
    }

    /**
     * 兜底函数
     *
     * @param e       异常
     * @param nluSid  nlu会话id
     * @param content 短信内容
     * @param nluCode nlu模型code
     * @return null
     */
    @Recover
    public NluIdentifyResponse nluRecover(Exception e, String nluSid, String content, String nluCode) {
        log.warn("兜底函数触发；参数:nluSid:{};content:{};nluCode:{}，", nluSid, content, nluCode, e);
        return null;
    }

    /**
     * 组装nlu请求头
     * @param nluSid nlu会话id
     * @param nluCode nlu模型code
     * @param candnum 指定QA问答返回结果最大个数。
     * @param scene_candnum 指定场景问答返回结果最大个数。
     * @return
     */
    private Map<String, String> buildNluHeader(String nluSid, String nluCode,String candnum,String scene_candnum) {
        String appKey = config.getNluInterfaceConfig().getAppKey();
        String devKey = config.getNluInterfaceConfig().getDevKey();
        String udid = config.getNluInterfaceConfig().getUdid();
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("task=recognise,candnum=").append(candnum).append(",scene_candnum=").append(scene_candnum)
                .append(",robotid=").append(nluCode);
        if (StringUtils.isNotBlank(nluSid)) {
            stringBuilder.append(",sid=").append(nluSid);
        }
        String taskConfig = stringBuilder.toString();
        String currentTime = DateFormatUtils.format(new Date(), "yyyy-MM-dd HH:mm:ss");
        String sign = MD5Util.getMD5Value(currentTime + devKey);
        Map<String, String> header = new HashMap<>();
        header.put("x-app-key", appKey);
        header.put("x-sdk-version", "8.0");
        header.put("x-request-date", currentTime);
        header.put("x-task-config", taskConfig);
        header.put("x-session-key", sign);
        header.put("x-udid", udid);

        log.info("nluIdentify,header:{}", JSON.toJSONString(header));
        return header;
    }


    public Headers setHeaders(Map<String, String> headersParams) {
        okhttp3.Headers.Builder headersBuilder = new okhttp3.Headers.Builder();
        for (Map.Entry<String, String> entry : headersParams.entrySet()) {
            headersBuilder.add(entry.getKey(), entry.getValue());
        }
        return headersBuilder.build();
    }


    /**
     * 捷通单条AI外呼任务上传接口
     * @param aiCallSendGetwayRequest   接口请求实体
     * @param tenant 租户
     * @return 推送接口响应
     */
    public AiCallSendGetWayResp singleAiCallTaskPush(AiCallSendGetwayRequest aiCallSendGetwayRequest, String tenant) {
        String body = JSON.toJSONString(aiCallSendGetwayRequest);
        AiCallConfig aiCallConfig = config.getAiCallConfig();
        log.info("捷通单条AI外呼任务上传接口请求地址,{},请求参数:{}",aiCallConfig.getOutboundCallSendPushUrl(), body);
        AiCallSendGetWayResp aiCallSendGetWayResp = null;
        try {
            aiCallSendGetWayResp = HttpClientUtil.httpPost(aiCallConfig.getOutboundCallSendPushUrl(), body,
                    AiCallUtil.buildAiCallHeader(aiCallConfig.getAppKeyAndSecret().get(tenant).get("appKey"), aiCallConfig.getAppKeyAndSecret().get(tenant).get("appSecret")),
                    AiCallSendGetWayResp.class,
                    RequestConfig.custom()
                            .setSocketTimeout(aiCallConfig.getOutboundCallReadTimeOut())
                            .setConnectTimeout(1000)
                            .build());
        } catch (Exception e) {
            log.error("捷通单条AI外呼任务上传接口失败,bizSerial,{}，url:{}",aiCallSendGetwayRequest.getBizSerial(), aiCallConfig.getOutboundCallSendPushUrl(), e);
        }
        log.info("捷通单条AI外呼任务上传接口,供应商响应参数:{}", JSON.toJSONString(aiCallSendGetWayResp));
        return aiCallSendGetWayResp;
    }

    /**
     * 捷通AI外呼任务（单条）话务结果查询
     * @param aiCallQueryResultRequest   接口请求实体
     * @param tenant 租户
     * @return 推送接口响应
     */
    public AiCallQueryResultResp getAiCallResult(AiCallQueryResultRequest aiCallQueryResultRequest, String tenant) {
        AiCallQueryResultResp aiCallQueryResultResp = null;
        AiCallConfig aiCallConfig = config.getAiCallConfig();
        try {
            aiCallQueryResultResp = HttpClientUtil.httpPost(aiCallConfig.getAiCallResultQueryUrl(), JSON.toJSONString(aiCallQueryResultRequest),
                    AiCallUtil.buildAiCallHeader(aiCallConfig.getAppKeyAndSecret().get(tenant).get("appKey"), aiCallConfig.getAppKeyAndSecret().get(tenant).get("appSecret")),
                    AiCallQueryResultResp.class,
                    RequestConfig.custom()
                            .setSocketTimeout(aiCallConfig.getAiCallResultQueryReadTimeOut())
                            .setConnectTimeout(1000)
                            .build());
        } catch (Exception e) {
            log.warn("捷通AI外呼任务（单条）话务结果查询失败,bizSerial,{}，url:{}",aiCallQueryResultRequest.getBizSerial(), aiCallConfig.getAiCallResultQueryUrl(), e);
        }
        log.info("捷通AI外呼任务（单条）话务结果查询,供应商响应参数:{}", JSON.toJSONString(aiCallQueryResultResp));
        return aiCallQueryResultResp;
    }

    /**
     * 捷通AI外呼任务取消接口
     * @param cancelRequestList   接口请求实体
     * @param tenant 租户
     * @return 取消接口响应
     */
    public AiCallCancelResp cancel(List<CancelRequest> cancelRequestList, String tenant) {
        AiCallCancelResp aiCallCancelResp = null;
        AiCallConfig aiCallConfig = config.getAiCallConfig();
        try {
            aiCallCancelResp = HttpClientUtil.httpPost(aiCallConfig.getAiCallTaskCancelUrl(), JSON.toJSONString(cancelRequestList),
                    AiCallUtil.buildAiCallHeader(aiCallConfig.getAppKeyAndSecret().get(tenant).get("appKey"), aiCallConfig.getAppKeyAndSecret().get(tenant).get("appSecret")),
                    AiCallCancelResp.class,
                    RequestConfig.custom()
                            .setSocketTimeout(aiCallConfig.getAiCallTaskCancelReadTimeOut())
                            .setConnectTimeout(1000)
                            .build());
            log.info("捷通AI外呼任务取消接口响应参数:{}", JSON.toJSONString(aiCallCancelResp));
        } catch (Exception e) {
            log.warn("捷通AI外呼任务取消接口调用失败,cancelRequestList,{}，url:{}",JSON.toJSONString(cancelRequestList), aiCallConfig.getAiCallTaskCancelUrl(), e);
        }
        return aiCallCancelResp;
    }

}
