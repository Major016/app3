package cn.fintecher.fplms.service.web;

import cn.caijiajia.collectioncore.common.req.PredictCallStrategyReq;
import cn.caijiajia.collectioncore.common.req.PredictSaveStrategyReq;
import cn.caijiajia.collectioncore.common.req.PredictUpdateStrategyReq;
import cn.caijiajia.collectioncore.common.resp.PredictListStrategyResp;
import cn.caijiajia.collectioncore.common.resp.PredictStrategyDetailResp;
import cn.caijiajia.collectioncore.feignclient.PredictCallFeignClient;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

/**
 * 预测外呼策略配置
 *
 * @author shijianpeng
 */
@RestController
@RequestMapping(value = "/api/predict/call")
public class PredictCallController {

    @Autowired
    private PredictCallFeignClient predictCallFeignClient;

    /**
     * 查询策略列表
     *
     * @param predictCallStrategyReq predictCallStrategyReq
     * @param userModel              userModel
     * @return PredictListStrategyResp
     */
    @GetMapping("/strategyList")
    public PredictListStrategyResp listStrategy(PredictCallStrategyReq predictCallStrategyReq, @ApiIgnore @CurrentOperator UserModel userModel) {
        predictCallStrategyReq.setTenantCode(userModel.getSelectTenantCode());
        return predictCallFeignClient.listStrategy(predictCallStrategyReq.getStrategyName(),
                predictCallStrategyReq.getRuleCode(),
                predictCallStrategyReq.getStatus(),
                predictCallStrategyReq.getTenantCode(),
                predictCallStrategyReq.getPageNum(),
                predictCallStrategyReq.getPageSize()
        );
    }

    /**
     * 预测外呼策略新增
     *
     * @param predictSaveStrategyReq predictSaveStrategyReq
     * @param userModel              userModel
     */
    @PostMapping("/strategy")
    public void saveStrategy(@RequestBody PredictSaveStrategyReq predictSaveStrategyReq, @ApiIgnore @CurrentOperator UserModel userModel) {
        predictSaveStrategyReq.setTenantCode(userModel.getSelectTenantCode());
        predictCallFeignClient.saveStrategy(predictSaveStrategyReq);
    }

    /**
     * 预测外呼策略更新
     *
     * @param predictUpdateStrategyReq predictUpdateStrategyReq
     * @param userModel                userModel
     */
    @PutMapping("/strategy")
    public void updateStrategy(@RequestBody @Validated PredictUpdateStrategyReq predictUpdateStrategyReq, @ApiIgnore @CurrentOperator UserModel userModel) {
        predictUpdateStrategyReq.setTenantCode(userModel.getSelectTenantCode());
        predictCallFeignClient.updateStrategy(predictUpdateStrategyReq);
    }

    /**
     * 预测外呼查询策略详情
     *
     * @param id id
     * @return PredictStrategyDetailResp
     */
    @GetMapping("/strategy/detail/{id}")
    public PredictStrategyDetailResp getStrategyDetail(@PathVariable("id") Long id) {
        return predictCallFeignClient.getStrategyDetail(id);
    }
}
