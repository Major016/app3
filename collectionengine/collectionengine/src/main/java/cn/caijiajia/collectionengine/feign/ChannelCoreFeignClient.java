package cn.caijiajia.collectionengine.feign;

import cn.caijiajia.collectionengine.dto.ChannelInfoResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "channelcore", path = "channelcore")
public interface ChannelCoreFeignClient {

    @GetMapping("/channel/info")
    public ChannelInfoResponse getChannelInfo(@RequestParam("uid") String uid, @RequestParam("orderNo") String orderNo);

}
