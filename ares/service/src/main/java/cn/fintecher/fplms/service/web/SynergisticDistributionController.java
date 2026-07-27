package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.enums.AssistType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseAssist;
import cn.fintecher.fplms.entity.domain.QCaseAssist;
import cn.fintecher.fplms.service.model.response.SynergisticDistributionResponse;
import cn.fintecher.fplms.service.model.request.CaseApplyRecordCommonRequest;
import cn.fintecher.fplms.service.model.request.CaseManualDistributionRequest;
import cn.fintecher.fplms.service.model.request.SynergisticDistributionRequestBase;
import cn.fintecher.fplms.service.repository.CaseAssistRepository;
import cn.fintecher.fplms.service.service.CaseAssistService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @Author: lei.huang
 * @Date: 2018/9/29 18:38
 * @Description:
 */
@RestController
@RequestMapping("/api/synergisticDistributionController")
@Api(value = "协催管理-诉讼待分配")
public class SynergisticDistributionController {

    private static final Logger logger = LoggerFactory.getLogger(SynergisticDistributionController.class);


    @Autowired
    private CaseAssistRepository caseAssistRepository;

    @Autowired
    private CaseAssistService caseAssistService;

    @ApiOperation(value = "协催管理-诉讼待分配-待分配列表", notes = "协催管理-诉讼待分配-待分配列表")
    @GetMapping(value = "/searchPendingList")
    public ResponseEntity<Page<SynergisticDistributionResponse>> searchPendingList(Pageable pageable, SynergisticDistributionRequestBase request,
                                                                                   @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to get searchPendingList");
        Page<SynergisticDistributionResponse> all = caseAssistService.searchPendingList(pageable, userModel, request);
        return ResponseEntity.ok().body(all);
    }

    @ApiOperation(value = "协催管理-诉讼待分配-委外诉讼分案", notes = "协催管理-诉讼待分配-委外诉讼分案")
    @PostMapping(value = "/outsourcingCases")
    public ResponseEntity<Void> outsourcingCases(@RequestBody CaseApplyRecordCommonRequest caseApplyRecordCommonRequest,
                                                 @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to innerManualDistributionRequest {}", caseApplyRecordCommonRequest);
        Iterable<CaseAssist> caseAssistRepositoryAll = caseAssistRepository.findAll(QCaseAssist.caseAssist.id.in(caseApplyRecordCommonRequest.getCaseIds()));
        List<CaseAssist> list = new ArrayList<>();
        for (CaseAssist caseAssist : caseAssistRepositoryAll) {
            caseAssist.setAssistType(AssistType.LAWER_OUT);
            caseAssist.setCaseDistributeTime(new Date());
            caseAssist.setTimeCreated(new Date());
            caseAssist.setOperatorId(userModel.getUserId());
            caseAssist.setOperatorRealName(userModel.getRealName());
            list.add(caseAssist);
        }
        caseAssistRepository.saveAll(list);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "协催管理-诉讼待分配-手动分案确认-分配给内催", notes = "协催管理-诉讼待分配-手动分案确认-分配给内催")
    @PostMapping(value = "/confirmDistributeCase")
    public ResponseEntity<Void> distributeCaseAssist(@RequestBody CaseManualDistributionRequest caseManualDistributionRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST to request to confirmDistributeCaseOut assist case info : {}", caseManualDistributionRequest);
        caseAssistService.confirmDistributeCase(caseManualDistributionRequest, userModel);
        return ResponseEntity.ok().body(null);
    }


    @ApiOperation(value = "协催管理-诉讼待分配-手动分案确认-分配给外访", notes = "协催管理-诉讼待分配-手动分案确认-分配给外访")
    @PostMapping(value = "/confirmDistributeCaseOut")
    public ResponseEntity<Void> distributeCaseAssistOut(@RequestBody CaseManualDistributionRequest caseManualDistributionRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST to request to confirmDistributeCaseOut assist case info : {}", caseManualDistributionRequest);
        caseAssistService.confirmDistributeCaseOut(caseManualDistributionRequest, userModel);
        return ResponseEntity.ok().body(null);
    }


}
