package cn.caijiajia.collection.feign;


import cn.caijiajia.collection.common.req.AoChuangContactReq;
import cn.caijiajia.collection.common.resp.AoChuangResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.Map;

@FeignClient(value = "aochuang",path = "${aochuang.workphone.url}")
public interface AuchuangWorkPhoneFeignClient {

    @PostMapping("/api/v1/devices/importContacts")
    AoChuangResp dataHandlerCommon(@RequestBody AoChuangContactReq aoChuangContactReq,@RequestHeader Map<String, String> header);
}
