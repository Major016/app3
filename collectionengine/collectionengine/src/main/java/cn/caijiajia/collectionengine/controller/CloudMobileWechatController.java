package cn.caijiajia.collectionengine.controller;

import cn.caijiajia.collectionengine.form.BaseResponse;
import cn.caijiajia.collectionengine.req.CloudMobileWechatExecStrategyReq;
import cn.caijiajia.collectionengine.resp.CloudMobileWechatExecStrategyResp;
import cn.caijiajia.collectionengine.service.CloudMobileWechatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * CloudMobileWechatController
 */
@RestController
public class CloudMobileWechatController {

    @Autowired
    private CloudMobileWechatService cloudMobileWechatService;
    /**
     * 执行云微信策略
     *
     * @param cloudMobileWechatExecStrategyReq 包含执行策略所需信息的请求对象
     * @return 包含执行策略结果的响应对象
     */
    @PostMapping("/cloud/wechat/strategy")
    public CloudMobileWechatExecStrategyResp cloudMobileWechatExecStrategy(@RequestBody CloudMobileWechatExecStrategyReq cloudMobileWechatExecStrategyReq) {

        return cloudMobileWechatService.cloudMobileWechatExecStrategy(cloudMobileWechatExecStrategyReq);
    }
}
