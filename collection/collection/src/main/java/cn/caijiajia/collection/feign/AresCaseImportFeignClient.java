package cn.caijiajia.collection.feign;

import cn.caijiajia.collection.common.req.ares.CaseImportReq;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "ares",path = "/ares")
@Service
public interface AresCaseImportFeignClient {
    @PostMapping("/api/caseImport/toManual")
    String caseImport(@RequestParam("p_u") String uid,@RequestBody CaseImportReq req);
}
