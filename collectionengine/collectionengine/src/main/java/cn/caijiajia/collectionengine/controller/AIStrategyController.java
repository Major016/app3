package cn.caijiajia.collectionengine.controller;

import cn.caijiajia.collectionengine.form.CommonResult;
import cn.caijiajia.collectionengine.req.AiNoticeStrategyReq;
import cn.caijiajia.collectionengine.req.UpdateRingingResultReq;
import cn.caijiajia.collectionengine.resp.AiNoticeStrategyResp;
import cn.caijiajia.collectionengine.service.AIStrategyService;
import cn.caijiajia.collectionengine.service.CallRecordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * ai动作相关接口
 */
@Slf4j
@RestController
@RequestMapping(value = "/ai")
@Api(description = "ai动作相关接口")
public class AIStrategyController {

    /**
     * 话务服务
     */
    @Autowired
    public AIStrategyService aiStrategyService;

    /**
     * ai通知动作
     * @param req req
     * @return CommonResult
     */
    @ApiOperation(value = "ai通知动作", notes = "ai通知动作")
    @PostMapping(value = "/notice/strategy")
    public CommonResult aiNoticeStrategy(@RequestBody AiNoticeStrategyReq req){
        return aiStrategyService.aiNoticeStrategy(req);
    }
}
