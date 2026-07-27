package cn.caijiajia.collection.controller;

import cn.caijiajia.collection.common.req.ReductionFrontDataReq;
import cn.caijiajia.collection.common.req.ReductionStrategyReq;
import cn.caijiajia.collection.common.req.ReductionUserDataReq;
import cn.caijiajia.collection.common.resp.ReductionFrontDataResp;
import cn.caijiajia.collection.common.resp.ReductionStrategyResp;
import cn.caijiajia.collection.common.resp.ReductionUserDataResp;
import cn.caijiajia.collection.service.ReductionService;
import cn.caijiajia.collection.service.ReductionStrategyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 减免查询
 *
 * @author shijianpeng
 */
@Slf4j
@RestController
@RequestMapping(value = "/reduction")
@Api("减免查询")
public class ReductionController {
    @Resource
    private ReductionService reductionService;
    @Resource
    private ReductionStrategyService reductionStrategyService;

    /**
     * 获取减免前置数据
     *
     * @param reductionFrontDataReq req
     * @return ReductionFrontDataResp
     */
    @Deprecated
    @ApiOperation(value = "减免前置数据获取", notes = "减免前置数据获取")
    @PostMapping("/front/data")
    public ReductionFrontDataResp getFrontData(@RequestBody ReductionFrontDataReq reductionFrontDataReq) {
        return reductionService.getFrontData(reductionFrontDataReq);
    }

    /**
     * 减免额度策略执行
     *
     * @param req req
     * @return ReductionStrategyResp
     */
    @ApiOperation(value = "减免额度策略执行", notes = "减免额度策略执行")
    @PostMapping("/strategy/execute")
    public ReductionStrategyResp executeAmtStrategy(@Valid @RequestBody ReductionStrategyReq req) {
        return reductionStrategyService.executeAmtStrategy(req);
    }

    /**
     * 减免用户数据获取
     *
     * @param req req
     * @return ReductionUserDataVO
     */
    @ApiOperation(value = "减免用户数据获取", notes = "减免用户数据获取")
    @PostMapping("/userData")
    public ReductionUserDataResp getUserData(@Valid @RequestBody ReductionUserDataReq req) {
        return reductionStrategyService.getUserData(req);
    }

}
