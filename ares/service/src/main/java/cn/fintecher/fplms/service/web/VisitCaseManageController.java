package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.QCaseInfoRecord;
import cn.fintecher.fplms.service.model.response.*;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.service.CaseInfoService;
import cn.fintecher.fplms.service.service.VisitCaseManageService;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * @Author: SunHao
 * @Description: 外访案件管理
 * @Date 2018/9/26
 */

@RestController
@RequestMapping("/api/visitCaseManageController")
@Api(value = "外访案件管理")
public class VisitCaseManageController {
    private static final Logger logger = LoggerFactory.getLogger(VisitCaseManageController.class);

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private CaseInfoService caseInfoService;

    @Autowired
    private VisitCaseManageService visitCaseManageService;
    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @ApiOperation(value = "外访待分配案件查询", notes = "外访待分配案件查询")
    @GetMapping(value = "/visitWaitDistribution")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query", value = "页数(0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query", value = "每页大小"),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序:属性名(asc|desc)")
    })
    public ResponseEntity<Page<VisitWaitDistributionResponse>> visitWaitDistribution(Pageable pageable, VisitWaitDistributionRequestBaseBase visitWaitDistributionRequest,
                                                                                     @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to visit wait distribution {}", visitWaitDistributionRequest);
        Page<VisitWaitDistributionResponse> result = visitCaseManageService.visitWaitDistribution(pageable, visitWaitDistributionRequest, userModel);

        return ResponseEntity.ok().body(result);
    }


    @ApiOperation(value = "外访个人案件池查询列表", notes = "外访个人案件池查询列表")
    @GetMapping(value = "/visitPersonalCasePool")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query", value = "页数(0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query", value = "每页大小"),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "根据什么排序：属性名(asc|desc)")
    })
    public ResponseEntity<Page<VisitPersonalCasePoolResponse>> visitPersonalCasePool(Pageable pageable, VisitPersonalCasePoolRequestBaseBase visitPersonalCasePoolRequest,
                                                                                     @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to visit personal case pool request {}", visitPersonalCasePoolRequest);
        Page<VisitPersonalCasePoolResponse> result = visitCaseManageService.visitPersonalCasePool(pageable, visitPersonalCasePoolRequest, userModel);

        return ResponseEntity.ok().body(result);

    }

    @ApiOperation(value = "外访个人案件池查询列表欠款金额统计", notes = "外访个人案件池查询列表欠款金额统计")
    @GetMapping(value = "/visitPersonalCasePoolAmount")
    public ResponseEntity<Map> visitPersonalCasePoolAmount(VisitPersonalCasePoolRequestBaseBase visitPersonalCasePoolRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        // 处理多法人
        BooleanBuilder queryBuilder = visitPersonalCasePoolRequest.generateCaseSearchQueryBuilder();
        // 数据权限
        queryBuilder.and(QCaseInfoRecord.caseInfoRecord.currentCollectorId.eq(userModel.getUserId()));
        Map<String, BigDecimal> map = new HashMap<>(16);
        map.put("totalAmount", caseInfoService.getTotalAmt(queryBuilder));
        return ResponseEntity.ok().body(map);
    }

    @ApiOperation(value = "外访团队案件池查询列表", notes = "外访团队案件池查询列表")
    @GetMapping(value = "/visitTeamCasePool")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query", value = "页数(0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query", value = "每页大小"),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "根据什么排序：属性名(asc|desc)")
    })
    public ResponseEntity<Page<VisitTeamCasePoolResponse>> visitTeamCasePool(Pageable pageable, VisitTeamCasePoolRequestBaseBase visitTeamCasePoolRequest,
                                                                             @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to visit team case pool request {}", visitTeamCasePoolRequest);
        Page<VisitTeamCasePoolResponse> result = visitCaseManageService.visitTeamCasePool(pageable, visitTeamCasePoolRequest, userModel);
        return ResponseEntity.ok().body(result);
    }

    @ApiOperation(value = "外访团队案件池查询列表欠款金额统计", notes = "外访团队案件池查询列表欠款金额统计")
    @GetMapping(value = "/visitTeamCasePoolAmount")
    public ResponseEntity<Map> visitTeamCasePoolAmount(VisitTeamCasePoolRequestBaseBase visitTeamCasePoolRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        // 处理多法人
        BooleanBuilder queryBuilder = visitTeamCasePoolRequest.generateCaseSearchQueryBuilder();
        // 数据权限
        queryBuilder.and(QCaseInfoRecord.caseInfoRecord.deptId.eq(userModel.getDeptId()))
                .or(QCaseInfoRecord.caseInfoRecord.currentCollectorId.eq(userModel.getUserId()));
        Map<String, BigDecimal> map = new HashMap<>(16);
        map.put("totalAmount", caseInfoService.getTotalAmt(queryBuilder));
        return ResponseEntity.ok().body(map);
    }

    @ApiOperation(value = "归C案件池查询列表", notes = "归C案件池查询列表")
    @GetMapping(value = "/visitReturnCCasePool")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<Page<VisitReturncPoolResponse>> visitReturnCasePool(Pageable pageable, VisitReturncPoolRequestBaseBase visitReturnPoolRequest,
                                                                              @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to visit return c case pool request {}", visitReturnPoolRequest);
        // 处理多法人
        BooleanBuilder builder = visitReturnPoolRequest.generateCaseSearchQueryBuilder();
        QCaseInfoRecord qCaseInfoRecord = QCaseInfoRecord.caseInfoRecord;
        // 数据权限
        builder.and(qCaseInfoRecord.deptId.eq(userModel.getDeptId())
                .or(qCaseInfoRecord.currentCollectorId.eq(userModel.getUserId()))
                .or(qCaseInfoRecord.currentCollectorId.eq(1L))
                .or(qCaseInfoRecord.deptId.eq(1L)));
        Page<CaseInfoRecord> search = caseInfoRecordRepository.findAll(builder, pageable);
        Type type = new TypeToken<List<VisitReturncPoolResponse>>() {
        }.getType();
        List<VisitReturncPoolResponse> visitReturnPoolResponses = modelMapper.map(search.getContent(), type);
        Page<VisitReturncPoolResponse> result = new PageImpl<>(visitReturnPoolResponses, search.getPageable(), search.getTotalElements());
        return ResponseEntity.ok().body(result);
    }

    @ApiOperation(value = "外访结清案件池查询列表", notes = "外访结清案件池查询列表")
    @GetMapping(value = "/visitSettleCasePool")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<Page<VisitSettleCasePoolResponse>> visitSettleCasePool(Pageable pageable, VisitSettleCasePoolRequestBaseBase visitSettleCasePoolRequest,
                                                                                 @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to visit settle case pool request{}", visitSettleCasePoolRequest);
        // 处理多法人
        BooleanBuilder builder = visitSettleCasePoolRequest.generateCaseSearchQueryBuilder();
        QCaseInfoRecord qCaseInfoRecord = QCaseInfoRecord.caseInfoRecord;
        // 数据权限
        builder.and(qCaseInfoRecord.deptId.eq(userModel.getDeptId())
                .or(qCaseInfoRecord.currentCollectorId.eq(userModel.getUserId()))
                .or(qCaseInfoRecord.currentCollectorId.eq(1L))
                .or(qCaseInfoRecord.deptId.eq(1L)));
        Page<CaseInfoRecord> search = caseInfoRecordRepository.findAll(builder, pageable);
        Type type = new TypeToken<List<VisitSettleCasePoolResponse>>() {
        }.getType();
        List<VisitSettleCasePoolResponse> visitSettleCasePoolResponses = modelMapper.map(search.getContent(), type);
        Page<VisitSettleCasePoolResponse> result = new PageImpl<>(visitSettleCasePoolResponses, search.getPageable(), search.getTotalElements());
        return ResponseEntity.ok().body(result);
    }

    @ApiOperation(value = "外访回收案件池查询列表", notes = "外访回收案件池查询列表")
    @GetMapping(value = "/visitRecoverCasePool")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<Page<VisitRecoverCasePoolResponse>> visitRecoverCasePool(Pageable pageable, VisitRecoverCasePoolRequestBaseBase visitRecoverCasePoolRequest,
                                                                                   @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to visit recover case pool request {}", visitRecoverCasePoolRequest);
        Page<VisitRecoverCasePoolResponse> result = visitCaseManageService.visitRecoverCasePool(pageable, visitRecoverCasePoolRequest, userModel);
        return ResponseEntity.ok().body(result);
    }

    @ApiOperation(value = "外访停催案件池查询列表", notes = "外访停催案件池查询列表")
    @GetMapping(value = "/visitPauseCasePool")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<Page<VisitPauseCasePoolResponse>> visitPauseCasePool(Pageable pageable, VisitPauseCasePoolRequestBaseBase visitPauseCasePoolRequest,
                                                                               @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to visit pause case pool request{}", visitPauseCasePoolRequest);
        Page<VisitPauseCasePoolResponse> result = visitCaseManageService.visitPauseCasePool(pageable, visitPauseCasePoolRequest, userModel);
        return ResponseEntity.ok().body(result);
    }
}
