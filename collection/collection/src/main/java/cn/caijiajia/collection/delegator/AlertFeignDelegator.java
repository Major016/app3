package cn.caijiajia.collection.delegator;

import cn.caijiajia.collection.dto.PostEmailForm;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * @Auther: roman.xu
 * @Date: 2019-04-22 11:09
 * @Description: alert feignClient
 */
@FeignClient(value = "alert",path ="/alert")
public interface AlertFeignDelegator {

    @PostMapping(value = "/pushMsg/sendEmails")
    void sendEmails(@RequestBody PostEmailForm postEmailForm);

}
