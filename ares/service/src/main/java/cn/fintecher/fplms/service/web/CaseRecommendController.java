package cn.fintecher.fplms.service.web;

import cn.caijiajia.collectionengine.feignCilent.CollectionengineFeignClient;
import cn.caijiajia.collectionengine.req.RecommendCaseHeartbeatReq;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.CaseRecommendBaseResponse;
import cn.fintecher.fplms.service.model.response.RecommendCaseInfoResponse;
import cn.fintecher.fplms.service.model.response.RecommendLikeStatusResponse;
import cn.fintecher.fplms.service.service.CaseRecommendService;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: CaseRecommendController
 *
 * @author: feiyang.duan
 * @date: 2022/12/7 5:21 PM
 * @description: 案件智能推荐相关业务
 */
@RestController
@RequestMapping("/api/recommend")
public class CaseRecommendController {

    @Autowired
    private CaseRecommendService caseRecommendService;

    @Autowired
    private CollectionengineFeignClient collectionEngineFeignClient;


    @GetMapping("pollCase/{nextFlag}")
    @ApiOperation(value = "获取推荐案件")
    public CaseRecommendBaseResponse<RecommendCaseInfoResponse> pollCase(@PathVariable(value = "nextFlag") Boolean nextFlag, @ApiIgnore @CurrentOperator UserModel userModel) {
        RecommendPollCaseRequest request = new RecommendPollCaseRequest();
        request.setNextFlag(nextFlag);
        return caseRecommendService.pollCase(request, userModel);
    }

    @PutMapping("case/like")
    @ApiOperation(value = "案件点赞/取消点赞")
    public CaseRecommendBaseResponse dealCaseLike(@RequestBody @Validated RecommendCaseLikeRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        caseRecommendService.dealCaseLike(request, userModel);
        return CaseRecommendBaseResponse.ok();
    }

    @PostMapping("case/save")
    @ApiOperation(value = "收藏该案件")
    public CaseRecommendBaseResponse dealCaseSave(@RequestBody @Validated RecommendCaseSaveRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        return caseRecommendService.dealCaseSave(request, userModel);
    }

    @PutMapping("case/release")
    @ApiOperation(value = "释放推荐锁定状态")
    public CaseRecommendBaseResponse releaseCaseRecommend(@RequestBody @Validated RecommendCaseReleaseRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        return caseRecommendService.releaseCaseRecommend(request, userModel);
    }

    @PostMapping("action/save")
    @ApiOperation(value = "保存动作流水")
    public CaseRecommendBaseResponse saveAction(@RequestBody @Validated RecommendActionRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        caseRecommendService.saveAction(request, userModel);
        return CaseRecommendBaseResponse.ok();
    }

    @GetMapping("case/likeStatus/{caseNumber}")
    @ApiOperation(value = "查询案件点赞状态")
    public CaseRecommendBaseResponse saveAction(@PathVariable(value = "caseNumber") String caseNumber, @ApiIgnore @CurrentOperator UserModel userModel) {
        if (StringUtils.isBlank(caseNumber)) {
            return CaseRecommendBaseResponse.error(201, "请传入案件号");
        }
        boolean likeStatus = caseRecommendService.latestLikeStatus(caseNumber, userModel.getUserId());
        RecommendLikeStatusResponse response = new RecommendLikeStatusResponse();
        response.setStatus(likeStatus ? 1 : 0);
        return CaseRecommendBaseResponse.ok(response);
    }

    @GetMapping("case/heartBeat/{caseNumber}")
    @ApiOperation(value = "案件保活")
    public CaseRecommendBaseResponse heartBeat(@PathVariable(value = "caseNumber") String caseNumber,@ApiIgnore @CurrentOperator UserModel userModel) {
        if (StringUtils.isBlank(caseNumber)) {
            return CaseRecommendBaseResponse.error(201, "请传入案件号");
        }
        RecommendCaseHeartbeatReq recommendCaseHeartbeatReq=new RecommendCaseHeartbeatReq();
        recommendCaseHeartbeatReq.setCaseNumber(caseNumber);
        recommendCaseHeartbeatReq.setCollectorId(userModel.getUserId());
        collectionEngineFeignClient.caseRecommendHeartbeat(recommendCaseHeartbeatReq);
        return CaseRecommendBaseResponse.ok();
    }


}
