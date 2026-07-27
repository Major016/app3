package cn.caijiajia.aresplus.application.feignclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * infoconverter
 */
@FeignClient(name = "infoconverter",path = "/infoconverter")
public interface InfoconverterFeignClient {

    /**
     * 根据提供的虚拟手机号码，获取真实的手机号码。
     *
     * @param fakeMobile 虚拟手机号码，作为路径变量传递。
     * @return 返回真实手机号码的字符串。
     */
    @GetMapping("/realMobile/get/{fakeMobile}")
    String getRealMobile(@PathVariable("fakeMobile")String fakeMobile);

}
