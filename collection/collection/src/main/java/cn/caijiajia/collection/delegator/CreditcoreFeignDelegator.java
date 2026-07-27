package cn.caijiajia.collection.delegator;

import cn.caijiajia.creditcore.common.req.CreditDataCollectReq;
import cn.caijiajia.creditcore.common.resp.CreditDataCollectResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/**
 * @author wp
 * @date 2020/7/17
 */
@FeignClient(value = "creditcore",path= "/creditcore")
public interface CreditcoreFeignDelegator {

    @GetMapping(value = "/credit/xiaodaiRhReportMgrV2")
    public Object xiaodaiRhReportMgrV2(@RequestParam("uid") String uid);


    @PostMapping("/credit/dataCollect")
    CreditDataCollectResp dataCollect(@RequestBody CreditDataCollectReq creditDataCollectReq);
}
