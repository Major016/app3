package cn.caijiajia.collectioncore.service.feign;

import cn.caijiajia.collectioncore.common.req.AiCallAssistRequest;
import cn.caijiajia.collectioncore.common.resp.AiCallAssistResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

/**
 * 此处本不应该手写ca feginClient，应当pom引入cc的feginClient包。由于本次上线的功能cc需提供新接口给ca用，ca需要提供新接口给cc用，这将导致依赖死锁。部署时将有一方失败（会找不到feginClient包），需要待另一方部署完成再次重新部署才能成功，为避免发布失败，妥协了手动写一个
 * @author andone1024
 */
@FeignClient(name = "callassist", path = "/callassist")
public interface CallAssistFeignClient {

    @PostMapping("/outbound/assist/aicall")
    AiCallAssistResp aiCallAssist(@RequestBody @Valid AiCallAssistRequest aiCallAssistRequest);



}
