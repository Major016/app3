package cn.caijiajia.collection.feignclient;

import cn.caijiajia.collection.common.resp.BScore;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

/**
 *
 * @author changyong
 * @date 2019/3/27 | 下午7:08
 *
 * @Description:
 */
@FeignClient(value = "collection",path = "/collection")
public interface DataHubFeignClient {

    @RequestMapping(value = "/{uid}/BScore", method = RequestMethod.GET)
    public BScore getBScore(@PathVariable("uid") String uid);
}
