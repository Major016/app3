package cn.fintecher.fplms.service.feign;

import cn.caijiajia.infoconverter.common.resp.PhoneHomeResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import cn.caijiajia.infoconverter.common.req.FakeMobileGenerateReq;


/**
 * @author xiongzixuan
 */
@FeignClient(name = "infoconverter",path = "/infoconverter")
public interface InfoconverterFeignClient {

    /**
     * 根据虚拟号获取真实号码
     * @param fakeMobile
     * @return
     */
    @GetMapping("/realMobile/get/{fakeMobile}")
    String getRealMobile(@PathVariable("fakeMobile")String fakeMobile);

    @PostMapping("/fakeMobile/generate")
    public String generateFakeMobile(@RequestBody FakeMobileGenerateReq fakeMobileGenerateReq);

    @GetMapping("/phone-homes/getPhoneHomeByPhoneNo")
    public PhoneHomeResp getPhoneHomeByPhoneNo(@RequestParam("mobile") String mobile);

}
