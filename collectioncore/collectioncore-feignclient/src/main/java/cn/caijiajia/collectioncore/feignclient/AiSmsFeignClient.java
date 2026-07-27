package cn.caijiajia.collectioncore.feignclient;

import cn.caijiajia.collectioncore.common.ServiceConstant;
import cn.caijiajia.collectioncore.common.req.aisms.AiSmsRecordQueryRequest;
import cn.caijiajia.collectioncore.common.req.aisms.AiSmsSendRequest;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.common.resp.aisms.AiSmsRecordDetailResp;
import cn.caijiajia.collectioncore.common.resp.aisms.AiSmsRecordListResp;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * AI交互式短信feignClient
 * @author liuxiang2640
 * @date 2024/05/11
 * description: AI交互式短信feignClient
 */
@FeignClient(name = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL)
public interface AiSmsFeignClient {

    /**
     * 交互式短信触发接口
     * @param aiSmsSendRequest req
     * @return 会话信息
     */
    @PostMapping(value = "/ai/sms/action/send")
    ResultDto<String> send(@RequestBody AiSmsSendRequest aiSmsSendRequest);

    /**
     * 交互短信流水查询
     * @param condition req
     * @return 短信流水
     */
    @PostMapping("/ai/sms/record/page")
    public ResultDto<PageBean<AiSmsRecordListResp>> getRecord(@RequestBody @Validated AiSmsRecordQueryRequest condition);

    /**
     * 查询交互短信详细信息以及会话上下文数据
     * @param id id
     * @return 数据
     */
    @GetMapping("/ai/sms/record/detail")
    public ResultDto<AiSmsRecordDetailResp> getRecordDetail(@RequestParam(value = "id", required = true) Long id);
}
