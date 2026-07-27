package cn.caijiajia.collection.feignclient;

import cn.caijiajia.collection.common.req.ThemisCaseJudgeReq;
import cn.caijiajia.collection.common.req.featurestore.FeatureStoreReq;
import cn.caijiajia.collection.common.resp.ThemisCaseJudgeResp;
import cn.caijiajia.collection.common.resp.featurestore.FeatureStoreResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/3/28
 */
@FeignClient(value = "collection", path = "/collection")
public interface FeatureKeyFeignClient {
    /**
     * 根据uid和手机号查询号码关系
     * @param uid
     * @param mobile
     * @return 号码关系
     */
    @GetMapping("/feature/key/getContactRelationByUidAndMobile")
    String getContactRelationByUidAndMobile(@RequestParam(value = "uid") String uid, @RequestParam(value = "mobile") String mobile);

    /**
     * 查询特征平台
     *
     * @param req req
     * @return FeatureStoreResp
     */
    @ApiOperation(value = "查询特征平台", notes = "查询特征平台")
    @PostMapping("/feature/store/get")
    FeatureStoreResp getFeatureValue(@RequestBody FeatureStoreReq req);

    @RequestMapping(value = "/feature/new/getMediateByUid", method = RequestMethod.GET)
    public Map<String,Object> getMediateByUid(@RequestParam("uid") String uid);

    /**
     * 是否themis系统案件
     *
     * @param req req
     * @return ThemisCaseJudgeResp
     */
    @ApiOperation(value = "是否themis系统案件", notes = "是否themis系统案件")
    @PostMapping("/feature/key/themis/case/judge")
    ThemisCaseJudgeResp isThemisCase(@Valid @RequestBody ThemisCaseJudgeReq req);
}