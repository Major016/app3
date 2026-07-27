package cn.fintecher.fplms.service.feign;

import cn.fintecher.fplms.common.model.request.CaseAllotReq;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "aresjob", path = "aresjob")
public interface AresjobFeignClient {

    @PostMapping("/api/caseAllotAlgorithmController/caseAllot")
    public void caseAllot(@RequestBody CaseAllotReq caseAllotReq);

}
