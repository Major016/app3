package cn.caijiajia.aresplus.application.feignclient;

import cn.caijiajia.aresplus.application.feignclient.req.CaseAllotReq;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * AresjobFeignClient
 */
@FeignClient(name = "aresjob", path = "aresjob")
public interface AresjobFeignClient {
    /**
     * 分配案件。
     * 该接口用于根据请求体中的案件分配需求，将案件分配给指定的处理人员或团队。
     *
     * @param caseAllotReq 请求体，包含案件分配的详细信息，如案件ID、处理人员ID等。
     *                     通过@RequestBody注解指示该参数为请求体中的JSON对象。
     * @return 无返回值
     */
    @PostMapping("/api/caseAllotAlgorithmController/caseAllot")
    public void caseAllot(@RequestBody CaseAllotReq caseAllotReq);

}
