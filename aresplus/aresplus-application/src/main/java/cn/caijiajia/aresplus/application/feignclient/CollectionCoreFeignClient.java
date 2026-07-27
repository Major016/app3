package cn.caijiajia.aresplus.application.feignclient;

import cn.caijiajia.aresplus.dto.req.sms.SendWorkPhoneMsgRequest;
import cn.caijiajia.collectioncore.common.req.PredictStopCallReq;
import cn.caijiajia.collectioncore.common.req.aisms.AiSmsSendRequest;
import cn.caijiajia.collectioncore.common.resp.PredictStopCallResp;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * collectioncore
 */
@FeignClient(value = "collectioncore", path = "collectioncore")
public interface CollectionCoreFeignClient {

    /**
     * 发送工作手机短信
     *
     * @param request 包含发送短信所需全部信息的请求体。@RequestBody注解表明该参数是请求体中的内容。
     *                SendWorkPhoneMsgRequest 类型应包含目标手机号、短信内容等必要字段。
     *
     * @return 该方法没有返回值，即void。发送操作的结果通常通过其他方式（如日志、回调）进行监控和处理。
     */
    @PostMapping("workphone/msg")
    void sendWorkPhoneMsg(@RequestBody SendWorkPhoneMsgRequest request);
    /**
     * 停止呼叫预测。
     *
     * @param reqList 一个包含预测停止呼叫请求的列表。每个请求包含停止呼叫的详细信息。
     *                请求体列表的元素类型为PredictStopCallReq。
     * @return 返回PredictStopCallResp对象，包含停止呼叫操作的响应信息。
     */
    @PostMapping("predict/stopCall")
    PredictStopCallResp stopCall(@RequestBody List<PredictStopCallReq> reqList);

    /**
     * 交互式短信触发接口
     * @param aiSmsSendRequest req
     * @return 会话信息
     */
    @PostMapping(value = "/ai/sms/action/send")
    ResultDto<String> send(@RequestBody AiSmsSendRequest aiSmsSendRequest);
}
