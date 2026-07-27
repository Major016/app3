package cn.caijiajia.collectioncore.service.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * @author wdy
 * @date 2022-06-22
 */
@FeignClient(name = "collection", path = "/collection")
public interface CollectionFeignClient {

    @GetMapping(value = "/feature/key/getPlcConstantConfig")
    List<String> queryConstantConfigByRuleCode(@RequestParam("parentParamCode") String parentParamCode);

    @GetMapping("/feature/key/getPhoneCodeParaphrase")
    String getPhoneCodeParaphrase(@RequestParam("callId") String callId);

    @GetMapping("/feature/key/getContIdByServiceId")
    Long getContIdByServiceId(@RequestParam(value = "caseNumber") String caseNumber,
                              @RequestParam(value = "phone") String phone);

    @GetMapping("/feature/key/getWorkPhoneCallInfoByUuid")
    Map<String,String> getWorkPhoneCallInfoByUuid(@RequestParam("callUuid") String callUuid);
}
