package cn.caijiajia.collectionengine.feign;

import cn.caijiajia.collectionengine.resp.AresCaseAndContactInfoResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "ares",path = "/ares")
public interface AresFeignClient {

    @GetMapping("/predict/call/common/case/contact/{caseNumber}")
    AresCaseAndContactInfoResp getCaseAndContactInfo(@PathVariable("caseNumber")String caseNumber);



}
