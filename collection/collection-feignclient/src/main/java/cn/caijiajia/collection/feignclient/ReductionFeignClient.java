package cn.caijiajia.collection.feignclient;

import cn.caijiajia.collection.common.req.ReductionFrontDataReq;
import cn.caijiajia.collection.common.req.ReductionStrategyReq;
import cn.caijiajia.collection.common.req.ReductionUserDataReq;
import cn.caijiajia.collection.common.resp.ReductionFrontDataResp;
import cn.caijiajia.collection.common.resp.ReductionStrategyResp;
import cn.caijiajia.collection.common.resp.ReductionUserDataResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

/**
 * 减免
 *
 * @author shijianpeng
 */
@FeignClient(value = "collection", path = "/collection")
public interface ReductionFeignClient {

    /**
     * 获取减免前置数据
     *
     * @param reductionFrontDataReq 入参
     * @return ReductionFrontDataResp
     * @see ReductionFeignClient#executeAmtStrategy(ReductionStrategyReq)
     */
    @Deprecated
    @PostMapping("/reduction/front/data")
    ReductionFrontDataResp getFrontData(@RequestBody ReductionFrontDataReq reductionFrontDataReq);

    /**
     * 减免额度策略执行
     *
     * @param req req
     * @return ReductionStrategyResp
     */
    @ApiOperation(value = "减免额度策略执行", notes = "减免额度策略执行")
    @Deprecated
    @PostMapping("/reduction/strategy/execute")
    ReductionStrategyResp executeStrategy(@Valid @RequestBody ReductionStrategyReq req);

    /**
     * 减免额度策略执行
     *
     * @param req req
     * @return ReductionStrategyResp
     */
    @ApiOperation(value = "减免额度策略执行", notes = "减免额度策略执行")
    @PostMapping("/reduction/strategy/execute")
    ReductionStrategyResp executeAmtStrategy(@Valid @RequestBody ReductionStrategyReq req);


    /**
     * 减免用户数据获取
     *
     * @param req req
     * @return ReductionUserDataVO
     */
    @ApiOperation(value = "减免用户数据获取", notes = "减免用户数据获取")
    @PostMapping("/reduction/userData")
    ReductionUserDataResp getUserData(@Valid @RequestBody ReductionUserDataReq req);
}
