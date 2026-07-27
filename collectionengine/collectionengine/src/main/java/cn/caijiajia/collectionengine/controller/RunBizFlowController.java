package cn.caijiajia.collectionengine.controller;

import cn.caijiajia.collectionengine.req.RunBizFlowReq;
import cn.caijiajia.collectionengine.resp.RunBizFlowResp;
import cn.caijiajia.collectionengine.service.CollectionengineInvokeBizflowService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2022/9/6
 */
@RestController
@Slf4j
public class RunBizFlowController {
    @Autowired
    CollectionengineInvokeBizflowService collectionengineInvokeBizflowService;

    @PostMapping("/runbizflow")
    public RunBizFlowResp runBizFlow(@RequestBody @Valid RunBizFlowReq runBizFlowReq) {
        return collectionengineInvokeBizflowService.runBizFlow(runBizFlowReq);
    }

}
