package cn.caijiajia.collection.feignclient;

import cn.caijiajia.collection.common.req.yundianmao.StopCallReq;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(value = "collection",path = "/collection")
public interface CollectionStopCallFeignClient {
    @PostMapping("/record/stopCall")
    String stopCall(@RequestBody StopCallReq stopCallReq);
}
