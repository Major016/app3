package cn.caijiajia.collection.feign;

import cn.caijiajia.urlconverter.common.req.BatchUrlReq;
import cn.caijiajia.urlconverter.common.req.UrlReq;
import cn.caijiajia.urlconverter.common.resp.TinyUrlsBatchResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

@FeignClient(name="urlconverter",path = "/urlconverter")
public interface UrlFeignclient {
    @RequestMapping(
            value = {"/tinyurls"},
            method = {RequestMethod.POST}
    )
    String convertTinyurl(@RequestBody UrlReq var1);

    @RequestMapping(
            value = {"/tinyurls/batch"},
            method = {RequestMethod.POST}
    )
    TinyUrlsBatchResp batchConvertTinyurl(@RequestBody BatchUrlReq var1);
}
