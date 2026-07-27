package cn.caijiajia.collection.delegator;

import cn.caijiajia.collection.dto.BehaviorScoreInfoResp;
import cn.caijiajia.realrisk.common.resp.CustomerBlockResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;


@FeignClient(value = "realrisk",path="/realrisk")
public interface RealRiskFeignDelegator {

    @GetMapping(value = "/getUserBehaviorScoreInfo")
    BehaviorScoreInfoResp getUserBehaviorScoreInfo(String uid);

    @RequestMapping(value = "/customer/{custNo}/blockCodes", method = RequestMethod.GET)
    CustomerBlockResp getBlockCodes(@PathVariable("custNo") String custNo);

}
