package cn.caijiajia.collection.feign;

import cn.caijiajia.collection.common.req.callassist.QueryCircuitConfReq;
import cn.caijiajia.collection.common.resp.callassist.QueryCircuitConfResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * callassist
 * @author qiumingli3368
 * @date 2024/7/3 16:08
 */
@FeignClient(name = "callassist",path = "/callassist")
@Service
public interface CallassistFeignClient {

    @PostMapping("/phone/get/circuit/list/")
    QueryCircuitConfResp getCircuitList(@RequestBody QueryCircuitConfReq req);
}
