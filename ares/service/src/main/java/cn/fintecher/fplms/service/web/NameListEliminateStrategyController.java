package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.EliminateStrategyType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.NameListEliminateStrategyLog;
import cn.fintecher.fplms.service.model.request.CaseNumberRequest;
import cn.fintecher.fplms.service.model.request.IdRequest;
import cn.fintecher.fplms.service.model.request.NameListEliminateStrategyRequest;
import cn.fintecher.fplms.service.model.request.NameListEliminateStrategySearchRequest;
import cn.fintecher.fplms.service.model.response.*;
import cn.fintecher.fplms.service.repository.NameListEliminateStrategyLogRepository;
import cn.fintecher.fplms.service.service.CaseApplyRecordService;
import cn.fintecher.fplms.service.service.NameListEliminateStrategyService;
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

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Optional;

/**
 * @Author yuanbo.cheng
 * @Description
 * @Date 2020/11/26 9:45
 */
@RestController
@RequestMapping("/api/nameListEliminateStrategyController")
@Api(value = "策略管理-名单剔除")
public class NameListEliminateStrategyController {
    private static final Logger logger = LoggerFactory.getLogger(NameListEliminateStrategyController.class);

    @Autowired
    private NameListEliminateStrategyService nameListEliminateStrategyService;

    @ApiOperation(value = "策略管理-查询名单剔除", notes = "策略管理-查询名单剔除")
    @GetMapping(value = "/getNameListEliminateStrategyList")
    public ResponseEntity<Page<NameListEliminateStrategyResponse>> getNameListEliminateStrategyList(NameListEliminateStrategySearchRequest nameListEliminateStrategySearchRequest,
                                                                                                    @ApiIgnore @CurrentOperator UserModel userModel, Pageable pageable) {
        logger.debug("REST request to getNameListEliminateStrategyList : {}", nameListEliminateStrategySearchRequest);
        Page<NameListEliminateStrategyResponse> strategyConfigPage = nameListEliminateStrategyService.getNameListEliminateStrategyList(nameListEliminateStrategySearchRequest, userModel, pageable);
        return ResponseEntity.ok().body(strategyConfigPage);
    }

    @ApiOperation(value = "保存名单剔除策略", notes = "保存名单剔除策略")
    @PostMapping(value = "/saveNameListEliminateStrategy")
    public ResponseEntity<Void> saveNameListEliminateStrategy(@RequestBody NameListEliminateStrategyRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to saveNameListEliminateStrategy : {}", request);
        nameListEliminateStrategyService.saveNameListEliminateStrategy(request, userModel);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "查询出一条名单剔除策略，用作查看或编辑", notes = "查询出一条名单剔除策略，用作查看或编辑")
    @GetMapping(value = "/findNameListEliminateStrategyById")
    public ResponseEntity<NameListEliminateStrategyResponse> findNameListEliminateStrategyById(IdRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to findNameListEliminateStrategyById : {}", "");
        NameListEliminateStrategyResponse nameListEliminateStrategyById = nameListEliminateStrategyService.findNameListEliminateStrategyById(request.getId(), userModel);
        return ResponseEntity.ok().body(nameListEliminateStrategyById);
    }

    @ApiOperation(value = "策略管理-查询名单剔除策略修改日志", notes = "策略管理-查询名单剔除策略修改日志")
    @GetMapping(value = "/getNameListEliminateStrategyLogList")
    public ResponseEntity<Page<NameListEliminateStrategyLogResponse>> getNameListEliminateStrategyLogList(IdRequest request, @ApiIgnore @CurrentOperator UserModel userModel, Pageable pageable) {
        logger.debug("REST request to getNameListEliminateStrategyLogList : {}", request.getId());
        Page<NameListEliminateStrategyLogResponse> nameListEliminateStrategyLogList = nameListEliminateStrategyService.getNameListEliminateStrategyLogList(request.getId(), userModel, pageable);
        return ResponseEntity.ok().body(nameListEliminateStrategyLogList);
    }

    @ApiOperation(value = "查询名单剔除审批记录", notes = "查询名单剔除审批记录")
    @GetMapping(value = "/findNameListEliminateStrategyRecordHistory")
    public ResponseEntity<List<CaseApplyHistoryResponse>> findNameListEliminateStrategyRecordHistory(IdRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        return null;
    }

    @ApiOperation(value = "根据账户号查询账户信息", notes = "根据账户号查询账户信息")
    @GetMapping(value = "/findCaseInfoByCaseNumber")
    public ResponseEntity<NameListCaseResponse> findCaseInfoByCaseNumber(CaseNumberRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to findCaseInfoByCaseNumber : {}", "");
        NameListCaseResponse caseInfoByCaseNumber = nameListEliminateStrategyService.findCaseInfoByCaseNumber(request.getCaseNumber());
        return ResponseEntity.ok().body(caseInfoByCaseNumber);
    }

    @ApiOperation(value = "根据客户号查询账户信息集合", notes = "根据客户号查询账户信息集合")
    @GetMapping(value = "/findCaseInfoByCustomerNo")
    public ResponseEntity<List<NameListCaseResponse>> findCaseInfoByCustomerNo(CaseNumberRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to findCaseInfoByCustomerNo : {}", "");
        List<NameListCaseResponse> caseInfoList = nameListEliminateStrategyService.findCaseInfoByCustomerNo(request.getCustomerNo());
        return ResponseEntity.ok().body(caseInfoList);
    }

    @ApiOperation(value = "名单剔除-上传名单剔除", notes = "名单剔除-上传名单剔除")
    @GetMapping(value = "/importNameListEliminate")
    public ResponseEntity<BatchAdjustResponse> importNameListEliminate(IdRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to importNameListEliminate : {}", "");
        BatchAdjustResponse batchAdjustResponse = nameListEliminateStrategyService.importNameListEliminate(request.getId(), userModel);
        return ResponseEntity.ok().body(batchAdjustResponse);
    }

    @ApiOperation(value = "名单剔除-下载剔除模板", notes = "名单剔除-下载剔除模板")
    @GetMapping(value = "/downLoadNameListEliminateTemplate")
    public ResponseEntity<String> downLoadNameListEliminateTemplate(@ApiIgnore @CurrentOperator UserModel userModel) {
        return ResponseEntity.ok().body(nameListEliminateStrategyService.downLoadNameListEliminateTemplate());
    }
}
