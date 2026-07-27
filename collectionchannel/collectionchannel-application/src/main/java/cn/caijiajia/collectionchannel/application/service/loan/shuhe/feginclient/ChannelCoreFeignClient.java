package cn.caijiajia.collectionchannel.application.service.loan.shuhe.feginclient;

import cn.caijiajia.collectionchannel.application.service.loan.shuhe.feginclient.resp.ChannelInfoResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * channelcore
 *
 * @author shijianpeng
 */
@FeignClient(name = "channelcore", path = "channelcore")
public interface ChannelCoreFeignClient {

    /**
     * 获取通道信息
     *
     * @param uid     uid
     * @param orderNo orderNo
     * @return ChannelInfoResp
     */
    @GetMapping("/channel/info")
    ChannelInfoResp getChannelInfo(@RequestParam("uid") String uid, @RequestParam("orderNo") String orderNo);

}

