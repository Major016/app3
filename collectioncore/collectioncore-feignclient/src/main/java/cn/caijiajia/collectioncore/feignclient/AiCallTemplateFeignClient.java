package cn.caijiajia.collectioncore.feignclient;

import cn.caijiajia.collectioncore.common.ServiceConstant;
import cn.caijiajia.collectioncore.common.req.AiCallCancelRequest;
import cn.caijiajia.collectioncore.common.req.AiCallSendRequest;
import cn.caijiajia.collectioncore.common.req.TemplateRealTimeParamRequest;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.common.resp.cycle.TemplateInfoResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@FeignClient(name = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL)
public interface AiCallTemplateFeignClient {

    @PostMapping(value = "/send")
    ResultDto send(@RequestBody AiCallSendRequest aiCallSendReq);


    @PutMapping(value = "/cancel/")
    ResultDto cancel(@RequestBody AiCallCancelRequest aiCallCancelRequest);


    @PostMapping("/aiCallTemplate/realTimeParam")
    Map<String, String> realTimeParam(@RequestBody TemplateRealTimeParamRequest req);


    @GetMapping("/aiCallTemplate/list")
    ResultDto<List<TemplateInfoResp>> getTemplateList(@RequestParam(value = "actionMode", required = false) String actionMode, @RequestParam(value = "channelCodes", required = false) List<String> channelCodes, @RequestParam(value = "templateCodes", required = false) List<String> templateCodes) ;

    @GetMapping("/aiCallTemplate/details")
    ResultDto<List<TemplateInfoResp>> getTemplateDetails(@RequestParam(value = "templateCodes") List<String> templateCodes);

}
