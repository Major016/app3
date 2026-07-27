package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.common.DictDTO;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.rule.AssistRuleCodeAddReq;
import cn.caijiajia.aresplus.dto.req.rule.AssistRuleCodeGetReq;
import cn.caijiajia.aresplus.dto.req.rule.AssistRuleCodeListReq;
import cn.caijiajia.aresplus.dto.req.rule.AssistRuleCodeUpdateReq;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.vo.rule.AssistRuleCodeListVo;
import cn.caijiajia.aresplus.dto.vo.rule.AssistRuleCodeVo;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.collectionbase.model.BaseUserModel;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.OutSourceWay;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.DateStrategy;
import cn.fintecher.fplms.entity.domain.HandleRemark;
import cn.fintecher.fplms.entity.domain.QueueSignHistory;
import cn.fintecher.fplms.entity.domain.RuleCodeModifyLog;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.*;
import cn.fintecher.fplms.service.service.RuleCodeService;
import cn.fintecher.fplms.service.service.enums.AlgorithmResourceTypeEnum;
import cn.hutool.http.HttpStatus;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Description 规则码
 * @Date 2020/11/18 14:37
 **/
@RestController
@RequestMapping("/api/caseQueueController")
@Api(value = "规则码管理")
public class RuleCodeController {

    private static final Logger logger = LoggerFactory.getLogger(RuleCodeController.class);

    @Autowired
    private RuleCodeService ruleCodeService;
    @Resource
    private AresPlusFeignClient aresPlusFeignClient;

    @ApiOperation(value = "调用定时任务", notes = "调用定时任务")
    @PostMapping(value = "/scheduled")
    public ResponseEntity scheduled(){
        return ResponseEntity.ok().build();
    }

    @ApiOperation(value = "规则码查询列表", notes = "规则码查询列表")
    @GetMapping(value = "/getAllQueueCases")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<Page<QueueCasesResponse>> getAllQueueCases(Pageable pageable, QueueCasesRequest queueCasesRequest,
                                                                     @ApiIgnore @CurrentOperator UserModel userModel) {
        Page<QueueCasesResponse> result = ruleCodeService.getAllQueueCases(pageable, queueCasesRequest, userModel);
        return ResponseEntity.ok().body(result);
    }

    @ApiOperation(value = "新增规则码", notes = "新增规则码")
    @PostMapping(value = "/add")
    public ResponseEntity addQueue(@Validated @RequestBody CaseQueueAddRequest caseQueueAddRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        // 如果传了算法金额配置,代表要进行算法配置
        if (Objects.nonNull(caseQueueAddRequest.getAlgorithm()) && StringUtils.isNotBlank(caseQueueAddRequest.getAlgorithm().getAmountType())) {
            caseQueueAddRequest.setAlgorithmFlag(Boolean.TRUE);
            this.checkAlgorithm(caseQueueAddRequest);
        }
        ruleCodeService.add(caseQueueAddRequest, userModel);
        return ResponseEntity.ok().build();
    }


    @ApiOperation(value = "经办设置", notes = "经办设置")
    @PostMapping(value = "/handlerSetting")
    public ResponseEntity handlerSetting(@Validated @RequestBody HandlerSettingRequest handlerSettingRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        ruleCodeService.handlerSetting(handlerSettingRequest, userModel);
        return ResponseEntity.ok().build();
    }

    @ApiOperation(value = "修改规则码信息", notes = "修改规则码信息")
    @PostMapping(value = "/update")
    public ResponseEntity updateRuleCode(@RequestBody CaseQueueAddRequest caseQueueAddRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        // 如果传了算法金额配置,代表要进行算法配置
        if (Objects.nonNull(caseQueueAddRequest.getAlgorithm()) && StringUtils.isNotBlank(caseQueueAddRequest.getAlgorithm().getAmountType())) {
            caseQueueAddRequest.setAlgorithmFlag(Boolean.TRUE);
            this.checkAlgorithm(caseQueueAddRequest);
        }
        ruleCodeService.updateRuleCode(caseQueueAddRequest, userModel);
        return ResponseEntity.ok().build();
    }

    private void checkAlgorithm(CaseQueueAddRequest caseQueueAddRequest){
        if (Objects.equals(caseQueueAddRequest.getAlgorithmFlag(), Boolean.TRUE)) {
            RuleCodeAlgorithmDTO algorithm = caseQueueAddRequest.getAlgorithm();
            if (Objects.equals(OutSourceWay.AUTOMATIC, caseQueueAddRequest.getOutSourceWay())) {
                List<RuleCodeAlgorithmDTO.Company> companyList = algorithm.getCompanyList();
                if (StringUtils.isBlank(algorithm.getAvoidType()) || StringUtils.isBlank(algorithm.getAmountType())
                        || StringUtils.isBlank(algorithm.getResourceType()) || CollectionUtils.isEmpty(companyList)) {
                    throw new CjjClientException(402, "请传入正确的委外公司算法配置");
                }
                if (StringUtils.isBlank(caseQueueAddRequest.getHandLevel())) {
                    throw new CjjClientException(402, "请传入正确的批次手别");
                }
                companyList.forEach(company -> {
                    if (Objects.isNull(company.getCompanyId()) || Objects.isNull(company.getDeptId())) {
                        throw new CjjClientException(402, "请传入正确的委外公司算法配置");
                    }
                    if (Objects.equals(AlgorithmResourceTypeEnum.CONFIG_BY_MANUAL.getType(), algorithm.getResourceType())) {
                        if (Objects.isNull(company.getPercentValue())) {
                            throw new CjjClientException(402, "请传入正确的委外公司算法配置");
                        }
                    }
                });
            }
        }
    }

    @ApiOperation(value = "批量修改规则码信息", notes = "批量修改规则码信息")
    @PostMapping(value = "/batchUpdate")
    public ResponseEntity<Integer> batchUpdateRuleCode(@RequestBody RuleCodeBatchUpdateRequest ruleCodeBatchUpdateRequest,
                                                       @ApiIgnore @CurrentOperator UserModel userModel) {
        try {
            // 如果传了算法金额配置,代表要进行算法配置
            if (Objects.nonNull(ruleCodeBatchUpdateRequest.getAlgorithm()) && StringUtils.isNotBlank(ruleCodeBatchUpdateRequest.getAlgorithm().getAmountType())) {
                ruleCodeBatchUpdateRequest.setAlgorithmFlag(Boolean.TRUE);
            }
            ruleCodeService.batchUpdateRuleCode(ruleCodeBatchUpdateRequest, userModel);
        } catch (Exception e) {
            logger.error("error", e);
            throw new CjjClientException(ErrorResponseConstant.RULE_CODE_BATCH_UPDATE_ERROR_CODE,
                    ErrorResponseConstant.RULE_CODE_BATCH_UPDATE_ERROR_MSG);
        }
        return ResponseEntity.ok().body(HttpStatus.HTTP_OK);
    }

    @ApiOperation(value = "分页查询规则码信息", notes = "分页查询规则码信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    @PostMapping(value = "/getAllRule")
    public ResponseEntity<Page<RuleCodeResponse>> getAllCaseQueue(@RequestBody(required = false) @Valid CaseQueueSearchRequest caseQueueSearchRequest,
                                                                  Pageable pageable,
                                                                  @ApiIgnore @CurrentOperator UserModel userModel) {
        // default sort
        if (pageable.getSort().isEmpty()) {
            Sort sort = new Sort(Sort.Direction.DESC, "createdAt");
            pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
        }
        return ResponseEntity.ok().body(ruleCodeService.getAllCaseQueue(caseQueueSearchRequest, pageable, userModel));
    }

    @ApiOperation(value = "获取列表未匹配上的规则码+名称信息录", notes = "获取列表未匹配上的规则码+名称信息录")
    @PostMapping(value = "/getAllRuleNotMatch")
    public ResponseEntity<RuleCodeNotMatchResponse> getAllRuleNotMatch(@RequestBody(required = false) @Valid CaseQueueSearchRequest caseQueueSearchRequest) {
        if (caseQueueSearchRequest == null) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.ok().body(ruleCodeService.getAllRuleNotMatch(caseQueueSearchRequest));
    }

    @ApiOperation(value = "查看", notes = "查看")
    @GetMapping(value = "/view")
    public ResponseEntity<CaseQueueMessageResponse> view(@RequestParam Long id) {
        return ResponseEntity.ok().body(ruleCodeService.view(id));
    }

    @ApiOperation(value = "查看规则码的经办人", notes = "查看规则码的经办人")
    @GetMapping(value = "/viewHandlerMessage")
    public ResponseEntity<List<User>> viewHandlerMessage(@RequestParam Long ruleId) {
        return ResponseEntity.ok().body(ruleCodeService.viewHandlerMessage(ruleId));
    }

    @ApiOperation(value = "手动分案查看规则码的经办信息", notes = "手动分案查看规则码的经办信息")
    @GetMapping(value = "/manualHandlerMessage")
    public ResponseEntity<Page<HandleResponse>> manualHandlerMessage(@RequestParam Long ruleId,Pageable pageable,
                                                                     @RequestParam String collectionType,
                                                                     @RequestParam String sourceType,
                                                                     @ApiIgnore @CurrentOperator UserModel userModel) {
        return ResponseEntity.ok().body(ruleCodeService.manualHandlerMessage(ruleId,pageable,userModel,collectionType,sourceType));
    }

    @ApiOperation(value = "试跑规则码查询", notes = "试跑规则码查询")
    @GetMapping(value = "/allRuleCodes")
    public ResponseEntity<List<RuleCodeResponse>> allRuleCodes(@ApiIgnore @CurrentOperator UserModel userModel) {
        return ResponseEntity.ok().body(ruleCodeService.allRuleCodes(userModel));
    }
    @ApiOperation(value = "查询所有规则码", notes = "试跑规则码查询")
    @GetMapping(value = "/getAllRuleCodes")
    public ResponseEntity<List<RuleCodeResponse>> getAllRuleCodes(@ApiIgnore @CurrentOperator UserModel userModel) {
        return ResponseEntity.ok().body(ruleCodeService.getAllRuleCodes(userModel.getSelectTenantCode()));
    }

    /**
     * 获取当前租户可用的规则分类选项
     *
     * @param userModel userModel
     * @return ResponseEntity<List<DictDTO>>
     */
    @ApiOperation(value = "获取当前租户可用的规则分类选项", notes = "根据租户业务类型返回作业方式下拉选项")
    @GetMapping(value = "/ruleCategoryOptions")
    public ResponseEntity<List<DictDTO>> getRuleCategoryOptions(@ApiIgnore @CurrentOperator UserModel userModel) {
        return aresPlusFeignClient.getRuleCategoryOptions(userModel.getSelectTenantCode(), userModel.getToken());
    }

    @ApiOperation(value = "队列审批需要查看的业务数据", notes = "队列审批需要查看的业务数据")
    @GetMapping(value = "/getQueueBusinessMessage")
    public ResponseEntity<CaseQueueMessageResponse> getQueueBusinessMessage(@RequestParam Long businessKey) {
        return ResponseEntity.ok().body(ruleCodeService.getQueueBusinessMessage(businessKey));
    }

    @ApiOperation(value = "队列审批需要查看的业务数据", notes = "队列审批需要查看的业务数据")
    @GetMapping(value = "/getBusinessMessage")
    public ResponseEntity<CaseQueueMessageResponse> getBusinessMessage(@RequestParam Long applyId) {
        return ResponseEntity.ok().body(ruleCodeService.getBusinessMessage(applyId));
    }

    @ApiOperation(value="渠道/队列标注历史",notes = "渠道/队列标注历史")
    @GetMapping(value = "/getQueueSignHis")
    public ResponseEntity<List<QueueSignHistory>> getQueueSignHis(@RequestParam Long queueId){
        return ResponseEntity.ok().body(ruleCodeService.getQueueSignHis(queueId));
    }


    @ApiOperation(value = "停用", notes = "停用")
    @GetMapping(value = "/updateStatus")
    public ResponseEntity updateStatus(@RequestParam Long id) {
        ruleCodeService.updateStatus(id);
        return ResponseEntity.ok().build();
    }

    @ApiOperation(value = "删除", notes = "删除")
    @DeleteMapping(value = "/delete")
    public ResponseEntity delete(@RequestParam Long id, @ApiIgnore @CurrentOperator UserModel userModel) {
        ruleCodeService.delete(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/queryAllDateStrategy")
    @ApiOperation(value = "查询所有日期策略", notes = "查询所有日期策略")
    public ResponseEntity<List<DateStrategy>> queryAllDateStrategy() {
        return ResponseEntity.ok().body(ruleCodeService.queryAllDateStrategy());
    }

    @GetMapping("/queryAllDateStrategy1")
    @ApiOperation(value = "查询所有日期策略", notes = "查询所有日期策略")
    public ResponseEntity<List<DateStrategy>> queryAllDateStrategy1() {
        return ResponseEntity.ok().body(ruleCodeService.queryAllDateStrategy1());
    }

    @ApiOperation(value = "查询队列修改信息", notes = "查询队列修改信息")
    @GetMapping(value = "/getAllQueueModifyLogs")
    public ResponseEntity<List<RuleCodeModifyLog>> getAllQueueModifyLogs(@RequestParam Long queueId, @ApiIgnore @CurrentOperator UserModel userModel) {
        return ResponseEntity.ok().body(ruleCodeService.getAllQueueModifyLogs(queueId));
    }

    @ApiOperation(value = "查询审批历史信息", notes = "查询审批历史信息")
    @GetMapping(value = "/getRecordByApplyId")
    public ResponseEntity<List<CaseApplyHistoryResponse>> getRecordByApplyId(@RequestParam Long applyId, @RequestParam ApplyCategory applyCategory, @ApiIgnore @CurrentOperator UserModel userModel) {
        return ResponseEntity.ok().body(ruleCodeService.applyRecord(applyId, userModel, applyCategory));
    }

    @ApiOperation(value = "队列案件池转派下一步", notes = "队列案件池转派下一步")
    @PostMapping(value = "/queueTransferCaseNext")
    public ResponseEntity<List<CaseTransferModel>> telTransferCaseNext(@RequestBody @Valid QueueTransferCaseRequest request,
                                                                       @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to telTransferCase {}", request);
        List<CaseTransferModel> caseTransferModels = ruleCodeService.telTransferCaseNext(request, userModel);
        return ResponseEntity.ok().body(caseTransferModels);
    }

    @ApiOperation(value = "队列案件池转派确定", notes = "队列案件池转派确定")
    @PostMapping(value = "/queueTransferCaseConfirm")
    public ResponseEntity<Void> telTransferCaseConfirm(@RequestBody @Valid QueueTransferCaseRequest request,
                                                       @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to telTransferCase {}", request);
        ruleCodeService.telTransferCaseConfirm(request, userModel);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "查看队列经办设置注记历史", notes = "查看队列经办设置注记历史")
    @GetMapping(value = "/getHandleRemarksByQueueId")
    public ResponseEntity<Page<HandleRemark>> getHandleRemarksByQueueId(Pageable pageable, @RequestParam Long id, @ApiIgnore @CurrentOperator UserModel userModel) {
        return ResponseEntity.ok().body(ruleCodeService.getHandleRemarksByQueueId(id, pageable));
    }

    @ApiOperation(value = "校验导入规则码", notes = "校验导入规则码")
    @PostMapping(value = "/checkResource")
    public ResponseEntity checkResource(@RequestParam("file") MultipartFile file, @RequestParam String type) throws IOException {
        return ruleCodeService.checkResource(file, type);
    }

    @ApiOperation(value = "导入规则码", notes = "导入规则码")
    @PostMapping(value = "/importResource")
    public ResponseEntity importResource(@RequestParam("file") MultipartFile file, @RequestParam String type ,@ApiIgnore @CurrentOperator UserModel userModel) {
        return ruleCodeService.importResource(file, type, userModel);
    }

    @ApiOperation(value = "传入机构id计算自动委外公司资源配比", notes = "传入机构id计算自动委外公司资源配比")
    @PostMapping(value = "/calculatePercentByDeptList")
    public ResponseEntity calculatePercent(@RequestBody @Validated DepartmentIdListRequest request) {
        if(CollectionUtils.isEmpty(request.getDeptIdList())){
            return ResponseEntity.ok().build();
        }
        List<BigDecimal> percentList = ruleCodeService.calculatePercent(request)
                .stream().map(RuleCodeDeptPercentResponse::getPercentValue).collect(Collectors.toList());
        return ResponseEntity.ok(percentList);
    }

    /**
     * 协催规则码列表查询
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<PageResponse < AssistRuleCodeListVo>>
     */
    @ApiOperation(value = "协催规则码列表查询", notes = "协催规则码列表查询")
    @PostMapping(value = "/assistRuleCode/list")
    public CommonResult<PageResponse<AssistRuleCodeListVo>> listAssistRuleCode(@Valid @RequestBody AssistRuleCodeListReq req,
                                                                               @ApiIgnore @CurrentOperator UserModel userModel) {
        req.setSelectTenantCode(userModel.getSelectTenantCode());
        return aresPlusFeignClient.listAssistRuleCode(req);
    }

    /**
     * 新增协催规则码
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<?>
     */
    @ApiOperation(value = "新增协催规则码", notes = "新增协催规则码")
    @PostMapping(value = "/assistRuleCode/add")
    public CommonResult<?> addAssistRuleCode(@Valid @RequestBody AssistRuleCodeAddReq req,
                                             @ApiIgnore @CurrentOperator UserModel userModel) {
        BaseUserModel baseUserModel = new BaseUserModel();
        baseUserModel.setUserName(userModel.getUserName());
        baseUserModel.setSelectTenantCode(userModel.getSelectTenantCode());
        req.setUserModel(baseUserModel);
        return aresPlusFeignClient.addAssistRuleCode(req);
    }

    /**
     * 更新协催规则码
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<?>
     */
    @ApiOperation(value = "更新协催规则码", notes = "更新协催规则码")
    @PostMapping(value = "/assistRuleCode/update")
    public CommonResult<?> updateAssistRuleCode(@Valid @RequestBody AssistRuleCodeUpdateReq req,
                                                @ApiIgnore @CurrentOperator UserModel userModel) {
        BaseUserModel baseUserModel = new BaseUserModel();
        baseUserModel.setUserName(userModel.getUserName());
        req.setUserModel(baseUserModel);
        return aresPlusFeignClient.updateAssistRuleCode(req);
    }

    /**
     * 协催规则码详情
     *
     * @param req       req
     * @return CommonResult<?>
     */
    @ApiOperation(value = "协催规则码详情", notes = "协催规则码详情")
    @PostMapping(value = "/assistRuleCode/get")
    public CommonResult<AssistRuleCodeVo> getAssistRuleCode(@Valid @RequestBody AssistRuleCodeGetReq req) {
        return aresPlusFeignClient.getAssistRuleCode(req);
    }

}
