package cn.caijiajia.collectioncore.feignclient;

import cn.caijiajia.collectioncore.common.ServiceConstant;
import cn.caijiajia.collectioncore.common.req.AgentsAiCallTaskPushRequest;
import cn.caijiajia.collectioncore.common.req.CallBackRequest;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author liuxiang2640
 * @date 2023/12/4
 * description: AI外呼feignClient
 */
@FeignClient(name = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL)
public interface AiCallFeignClient {

    /**
     * 坐席AI外呼任务推送接口，通过该接口推送给对应供应商
     * @param agentsAiCallTaskPushRequest
     * @return
     * }
     */
    @PostMapping(value = "/agentsAiCallTask/send")
    ResultDto agentsAiCallTaskSend(@RequestBody AgentsAiCallTaskPushRequest agentsAiCallTaskPushRequest);

    /**
     * AI外呼单条话务回调接口
     *
     * @param callBackRequest 单条话务回调请求
     * @return 处理结果
     */
    @PostMapping(value = "/aicall/single/callback")
    ResultDto aiSingleCallback(@RequestBody CallBackRequest callBackRequest);
}
