package cn.caijiajia.collection.feign;

import cn.caijiajia.infoconverter.common.resp.PhoneHomeResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "infoconverter",path = "/infoconverter")
public interface InfoconverterFeignClient {

    @GetMapping("/phone-homes/getPhoneHomeByPhoneNo")
    public PhoneHomeResp getPhoneHomeByPhoneNo(@RequestParam("mobile") String mobile);

}
