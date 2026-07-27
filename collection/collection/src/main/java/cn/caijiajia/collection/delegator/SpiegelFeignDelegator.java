package cn.caijiajia.collection.delegator;

import cn.caijiajia.collection.bo.spiegel.SpiUserAudit;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @Auther: cy
 * @Date: 2019-04-22 11:09
 * @Description: alert feignClient
 */
@FeignClient(value = "spiegel")
public interface SpiegelFeignDelegator {

    @GetMapping(value = "/spi/record")
    public Object spiRecord(@RequestParam("uid") String uid,
                             @RequestParam(value = "pageNumber") Integer pageNumber,
                             @RequestParam(value = "pageSize") Integer pageSize);

    @GetMapping(value = "/spi/conclusion")
    public List<SpiUserAudit> spiConclusion(@RequestParam(value = "uid") String uid);

}
