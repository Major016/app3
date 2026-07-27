package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.enums.AssistType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseAssist;
import cn.fintecher.fplms.entity.domain.QCaseAssist;
import cn.fintecher.fplms.service.model.response.CaseAssistResponse;
import cn.fintecher.fplms.service.model.request.CaseAssistRequestBase;
import cn.fintecher.fplms.service.model.request.CaseManualDistributionRequest;
import cn.fintecher.fplms.service.model.request.CaseMarkParams;
import cn.fintecher.fplms.service.repository.CaseAssistRepository;
import cn.fintecher.fplms.service.service.CaseAssistService;
import com.alibaba.fastjson.JSONObject;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.lang.reflect.Type;
import java.util.List;

/**
 * @Author: 案件诉讼
 * @Date: 2018-09-21 10:26
 * @Description:
 */
@RestController
@RequestMapping("/api/caseAssistController")
@Api(value = "协催管理-诉讼案件")
public class CaseAssistController {

    private static final Logger logger = LoggerFactory.getLogger(CaseAssistController.class);
    @Autowired
    CaseAssistRepository caseAssistRepository;
    @Autowired
    ModelMapper modelMapper;
    @Autowired
    CaseAssistService caseAssistService;

    @ApiOperation(value = "协催管理-诉讼案件-内部诉讼", notes = "协催管理-诉讼案件-内部诉讼")
    @GetMapping(value = "/queryCaseAssistlist")
    public ResponseEntity<Page<CaseAssistResponse>> queryCaseAssistList(CaseAssistRequestBase caseLawsuitRequest, @ApiIgnore @CurrentOperator UserModel userModel, Pageable pageable) {
        logger.debug("REST request to CaseAssist info : {} ", caseLawsuitRequest);
        BooleanBuilder booleanBuilder = caseLawsuitRequest.generateQuery();
        booleanBuilder.and(QCaseAssist.caseAssist.assistDeptCode.like(userModel.getDeptCode().concat("%")));
        booleanBuilder.and(QCaseAssist.caseAssist.assistType.eq(AssistType.LAWER_IN));
        Page<CaseAssist> caseInfoRepositoryAll = caseAssistRepository.findAll(booleanBuilder, pageable);
        Type type = new TypeToken<List<CaseAssistResponse>>() {
        }.getType();
        List<CaseAssistResponse> caseAssistResponses = modelMapper.map(caseInfoRepositoryAll.getContent(), type);
        Page<CaseAssistResponse> result = new PageImpl<>(caseAssistResponses, caseInfoRepositoryAll.getPageable(), caseInfoRepositoryAll.getTotalElements());
        return ResponseEntity.ok().body(result);
    }

    @ApiOperation(value = "协催管理-协催管理-重新分配", notes = "协催管理-诉讼案件-重新分配")
    @GetMapping(value = "/newDistributeCaseAssist")
    public ResponseEntity<Void> newDistributeCaseAssist(CaseManualDistributionRequest caseManualDistributionRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to newDistributeCaseAssist info : {} ", caseManualDistributionRequest);
        caseAssistService.newdistributeCaseAssistInfos(caseManualDistributionRequest, userModel);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "协催管理-外访待分配-数据显示", notes = "协催管理-外访待分配-数据显示")
    @GetMapping(value = "/getAllWaitVisitCaseAssist")
    public ResponseEntity<Page<CaseAssistResponse>> getAllWaitVisitCaseAssist(CaseAssistRequestBase caseAssistRequest, @ApiIgnore @CurrentOperator UserModel userModel, Pageable pageable) {
        logger.debug("REST to request to get all wait case assist info : {} ", caseAssistRequest);
        Page<CaseAssistResponse> result = caseAssistService.getAllWaitVisitCaseAssist(caseAssistRequest, userModel, pageable);
        return ResponseEntity.ok().body(result);
    }

    @ApiOperation(value = "协催管理-外访催收-数据显示", notes = "协催管理-外访催收-数据显示")
    @GetMapping(value = "/getAllVisitCaseAssist")
    public ResponseEntity<Page<CaseAssistResponse>> getAllVisitCaseAssist(CaseAssistRequestBase caseAssistRequest, @ApiIgnore @CurrentOperator UserModel userModel, Pageable pageable) {
        logger.debug("REST to request to get all case assist info : {} ", caseAssistRequest);
        Page<CaseAssistResponse> result = caseAssistService.getAllVisitCaseAssist(pageable, userModel, caseAssistRequest);
        return ResponseEntity.ok().body(result);
    }

    @ApiOperation(value = "协催管理-外访待分配-分案", notes = "协催管理-外访待分配-分案")
    @PostMapping(value = "/distributeCaseAssist")
    public ResponseEntity<Void> distributeCaseAssist(@RequestBody CaseManualDistributionRequest caseManualDistributionRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST to request to distribute assist case info : {}", caseManualDistributionRequest);
        caseAssistService.distributeCaseAssistInfos(caseManualDistributionRequest, userModel);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "协催管理-外访案件-案件标色", notes = "协催管理-外访案件-案件标色")
    @PostMapping(value = "/markCaseAssistColor")
    public ResponseEntity<Void> markCaseAssistColor(@RequestBody CaseMarkParams caseMarkParams, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST to request to mark assist case info : {}", caseMarkParams);
        caseAssistService.markCaseAssistColor(caseMarkParams, userModel);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "协催管理-电催待分配-数据显示", notes = "协催管理-电催待分配-数据显示")
    @GetMapping(value = "/getAllWaitTelCaseAssist")
    public ResponseEntity<Page<CaseAssistResponse>> getAllWaitTelCaseAssist(CaseAssistRequestBase caseAssistRequest, @ApiIgnore @CurrentOperator UserModel userModel, Pageable pageable) {
        logger.debug("REST to request to get all wait case assist info : {} ", caseAssistRequest);
        Page<CaseAssistResponse> result = caseAssistService.getAllWaitTelCaseAssist(caseAssistRequest, userModel, pageable);
        return ResponseEntity.ok().body(result);
    }

    @ApiOperation(value = "协催管理-电催催收-数据显示", notes = "协催管理-电催催收-数据显示")
    @GetMapping(value = "/getAllTelCaseAssist")
    public ResponseEntity<Page<CaseAssistResponse>> getAllTelCaseAssist(CaseAssistRequestBase caseAssistRequest, @ApiIgnore @CurrentOperator UserModel userModel, Pageable pageable) {
        logger.debug("REST to request to get all case assist info : {} ", caseAssistRequest);
        Page<CaseAssistResponse> result = caseAssistService.getAllTelCaseAssist(pageable, userModel, caseAssistRequest);
        return ResponseEntity.ok().body(result);
    }

    @ApiOperation(value = "协催管理-法务待分配-数据显示", notes = "协催管理-法务待分配-数据显示")
    @GetMapping(value = "/getAllWaitLegalCaseAssist")
    public ResponseEntity<Page<CaseAssistResponse>> getAllWaitLegalCaseAssist(CaseAssistRequestBase caseAssistRequest, @ApiIgnore @CurrentOperator UserModel userModel, Pageable pageable) {
        logger.debug("REST to request to get all wait case assist info : {} ", caseAssistRequest);
        Page<CaseAssistResponse> result = caseAssistService.getAllWaitLegalCaseAssist(caseAssistRequest, userModel, pageable);
        return ResponseEntity.ok().body(result);
    }

    @ApiOperation(value = "协催管理-法务催收-数据显示", notes = "协催管理-法务催收-数据显示")
    @GetMapping(value = "/getAllLegalCaseAssist")
    public ResponseEntity<Page<CaseAssistResponse>> getAllLegalCaseAssist(CaseAssistRequestBase caseAssistRequest, @ApiIgnore @CurrentOperator UserModel userModel, Pageable pageable) {
        logger.debug("REST to request to get all case assist info : {} ", caseAssistRequest);
        Page<CaseAssistResponse> result = caseAssistService.getAllLegalCaseAssist(pageable, userModel, caseAssistRequest);
        return ResponseEntity.ok().body(result);
    }

}
