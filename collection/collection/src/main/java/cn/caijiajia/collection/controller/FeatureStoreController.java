package cn.caijiajia.collection.controller;

import cn.caijiajia.collection.common.req.featurestore.FeatureStoreReq;
import cn.caijiajia.collection.common.resp.featurestore.FeatureStoreResp;
import cn.caijiajia.collection.service.FeatureStoreService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 特征平台相关接口
 *
 * @author shijianpeng
 */
@Api(value = "特征平台相关接口")
@Slf4j
@RestController
public class FeatureStoreController {
    @Resource
    private FeatureStoreService featureStoreService;

    /**
     * 查询特征平台
     *
     * @param req req
     * @return FeatureStoreResp
     */
    @ApiOperation(value = "查询特征平台", notes = "查询特征平台")
    @PostMapping("/feature/store/get")
    public FeatureStoreResp getFeatureValue(@RequestBody FeatureStoreReq req) {
        return featureStoreService.getFeatureValue(req);
    }

}
