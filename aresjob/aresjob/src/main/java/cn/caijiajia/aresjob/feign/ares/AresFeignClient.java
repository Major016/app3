package cn.caijiajia.aresjob.feign.ares;

import cn.caijiajia.aresjob.feign.ares.req.SendMsgRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "ares", path = "/ares")
public interface AresFeignClient {

    @PostMapping(value = "/api/msgNotice/sendMsgByCaseNumbers")
    void sendMsgByCaseNumbers(@RequestBody SendMsgRequest request);

}
