package cn.caijiajia.aresplus.controller.caseInfo;

import cn.caijiajia.aresplus.annotation.CurrentOperator;
import cn.caijiajia.aresplus.application.service.CaseInfoService;
import cn.caijiajia.aresplus.application.service.caseinfo.CaseScreenAssistService;
import cn.caijiajia.aresplus.application.service.caseinfo.ConsultRepaymentService;
import cn.caijiajia.aresplus.application.service.loan.LoanService;
import cn.caijiajia.aresplus.application.service.tag.TagService;
import cn.caijiajia.aresplus.application.service.user.QueueService;
import cn.caijiajia.aresplus.domain.vo.QueueNameRuleCodeVo;
import cn.caijiajia.aresplus.domain.vo.QueueRuleCodeVo;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.CollectionAchieveListReq;
import cn.caijiajia.aresplus.dto.req.LostContactRepairActionRequest;
import cn.caijiajia.aresplus.dto.req.LostContactSubmitRequest;
import cn.caijiajia.aresplus.dto.req.caseinfo.*;
import cn.caijiajia.aresplus.dto.req.loan.LoanRequest;
import cn.caijiajia.aresplus.dto.req.med.HistoryMedCaseInfoReq;
import cn.caijiajia.aresplus.dto.req.med.MedCaseInfoCloseReq;
import cn.caijiajia.aresplus.dto.req.med.MedCaseLeaveUpdateReq;
import cn.caijiajia.aresplus.dto.req.med.MedCaseUpdateStatusReq;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import cn.caijiajia.aresplus.dto.resp.LostContactRepairActionResponse;
import cn.caijiajia.aresplus.dto.resp.LostContactSubmitResponse;
import cn.caijiajia.aresplus.dto.resp.caseinfo.*;
import cn.caijiajia.aresplus.dto.resp.med.HistoryMedCaseInfoResp;
import cn.caijiajia.aresplus.dto.vo.loan.LoanVO;
import cn.caijiajia.collectionbase.req.ManualAllotRequest;
import cn.caijiajia.framework.exceptions.CjjException;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 案件
 *
 * @author shijianpeng
 */
@RestController
@RequestMapping("/case")
public class CaseInfoController {
    @Resource
    private CaseInfoService caseInfoService;
    @Resource
    private LoanService loanService;
    @Resource
    private QueueService queueService;
    @Resource
    private TagService tagService;
    @Resource
    private CaseScreenAssistService caseScreenAssistService;
    @Resource
    private ConsultRepaymentService consultRepaymentService;

    /**
     * Calculate real time total overdue amount common result.
     *
     * @param req the req
     * @return the common result
     */
    @ApiOperation(value = "计算实时逾期金额", notes = "计算实时逾期金额")
    @PostMapping(value = "/calculate/realtime/overdueAmount")
    public CommonResult<?> calculateRealTimeTotalOverdueAmount(@Valid @RequestBody CaseInfoReq req) {
        caseInfoService.calculateRealTimeTotalOverdueAmount(req.getCaseNumber());
        return CommonResultUtil.success();
    }

    /**
     * Gets case info record simple.
     *
     * @param req       the req
     * @param userModel the user model
     * @return the case info record simple
     */
    @ApiOperation(value = "获取简单的分案信息", notes = "获取简单的分案信息")
    @PostMapping(value = "/info/record/simple/get")
    public Map<String, Object> getCaseInfoRecordSimple(@RequestBody CaseInfoReq req, @ApiIgnore @CurrentOperator UserModel userModel) {
        return caseInfoService.getCaseInfoRecordSimple(req.getCaseNumber(), userModel);
    }

    /**
     * Gets in loan list.
     *
     * @param request   the request
     * @param userModel the user model
     * @return the in loan list
     */
    @ApiOperation(value = "订单-入催", notes = "订单-入催")
    @PostMapping(value = "/loan/in/list")
    public CommonResult<PageResponse<LoanVO>> getInLoanList(@Valid @RequestBody LoanRequest request,
                                                            @ApiIgnore @CurrentOperator UserModel userModel) {
        return loanService.getInLoanList(request, userModel);
    }

    /**
     * Gets all loan list.
     *
     * @param request   the request
     * @param userModel the user model
     * @return the all loan list
     */
    @ApiOperation(value = "订单-全部", notes = "订单-全部")
    @PostMapping(value = "/loan/all/list")
    public CommonResult<PageResponse<LoanVO>> getAllLoanList(@Valid @RequestBody LoanRequest request,
                                                             @ApiIgnore @CurrentOperator UserModel userModel) {
        return loanService.getAllLoanList(request, userModel);
    }

    /**
     * Gets queue name rule code list.
     *
     * @return the queue name rule code list
     */
    @ApiOperation(value = "获取队列名称-规则码映射关系", notes = "获取队列名称-规则码映射关系")
    @PostMapping(value = "/queue/queueName/ruleCode/list")
    public CommonResult<List<QueueNameRuleCodeVo>> getQueueNameRuleCodeList() {
        return CommonResultUtil.success(queueService.getQueueNameRuleCodeList());
    }

    /**
     * Gets queue rule code by rule code.
     *
     * @param ruleCode the rule code
     * @return the queue rule code by rule code
     */
    @ApiOperation(value = "根据规则码获取队列信息", notes = "根据规则码获取队列信息")
    @GetMapping(value = "/queue/get")
    public QueueRuleCodeVo getQueueRuleCodeByRuleCode(@RequestParam(value = "ruleCode") String ruleCode) {
        return queueService.getQueueRuleCodeByRuleCode(ruleCode);
    }

    /**
     * Gets effective name list.
     *
     * @param userModel the user model
     * @return the effective name list
     */
    @ApiOperation(value = "获取有效的客户标签", notes = "获取有效的客户标签")
    @PostMapping(value = "/tag/effective/name/list")
    public CommonResult<List<String>> getEffectiveNameList(@ApiIgnore @CurrentOperator UserModel userModel) {
        return CommonResultUtil.success(tagService.getEffectiveNameList(userModel));
    }

    /**
     * Tel manual allot.
     *
     * @param request   the request
     * @param userModel the user model
     */
    @ApiOperation(value = "电催和调解作业手动分案", notes = "电催主催分案及电催调解的协催分案")
    @PostMapping("/tel/manualAllot")
    public void telManualAllot(@RequestBody @Valid ManualAllotRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        caseInfoService.telOrMedManualAllot(request, userModel);
    }

    /**
     * Relation case list page response.
     *
     * @param req the req
     * @return the page response
     */
    @ApiOperation(value = "关联案件列表", notes = "关联案件列表")
    @PostMapping("med/relationCaseList")
    public PageResponse<HistoryMedCaseInfoResp> relationCaseList(@RequestBody @Valid HistoryMedCaseInfoReq req) {
        return caseInfoService.relationCaseList(req);
    }

    /**
     * 处理调解案例关闭请求
     *
     * 本方法用于处理调解案例的关闭请求，根据传入的调解案例信息和当前操作员信息，
     * 执行医疗案例的关闭操作。请求体和参数验证通过spring框架注解实现。
     *
     * @param req 包含调解案例关闭所需的必要信息的请求体
     * @param userModel 当前操作员的用户模型，用于鉴权或操作员信息记录等目的
     */
    @ApiOperation(value = "调解案件结案", notes = "调解案件结案")
    @PostMapping("/med/caseClose")
    public void medCaseClose(@RequestBody @Valid MedCaseInfoCloseReq req, @ApiIgnore @CurrentOperator UserModel userModel) {
        caseInfoService.medCaseClose(req, userModel);
    }

    /**
     * Med case up date status boolean.
     *
     * @param req the req
     * @return the boolean
     */
    @ApiOperation(value = "调解案件更新状态", notes = "调解案件更新状态")
    @PostMapping("/med/caseUpDateStatus")
    public Boolean medCaseUpDateStatus(@RequestBody @Valid MedCaseUpdateStatusReq req) {
        return caseInfoService.medCaseUpDateStatus(req);
    }

    /**
     * 调解案件留案更新
     *
     * @param req req
     */
    @ApiOperation(value = "调解案件留案更新", notes = "调解案件留案更新")
    @PostMapping("/med/leave/update")
    public void medCaseLeaveUpdate(@RequestBody @Valid MedCaseLeaveUpdateReq req) {
        caseInfoService.medCaseLeaveUpdate(req);
    }

    /**
     * 同屏辅助权限校验
     *
     * @param req req
     * @return CaseScreenAssistAuthResp
     */
    @ApiOperation(value = "同屏辅助权限校验", notes = "同屏辅助权限校验")
    @PostMapping(value = "/screen/assist/auth")
    public CaseScreenAssistAuthResp authScreenAssist(@Valid @RequestBody CaseScreenAssistAuthReq req) {
        CaseScreenAssistAuthResp resp = new CaseScreenAssistAuthResp();
        // 鉴权
        boolean authResult = caseScreenAssistService.authScreenAssist(req);
        if (authResult) {
            resp.setResult(true);
            return resp;
        }
        // 越权
        resp.setResult(false);
        resp.setMsg(ErrorResponseConstant.DATA_AUTH_ERROR_MSG);
        return resp;
    }

    /**
     * 记录同屏辅助流水
     *
     * @param req req
     * @return CaseScreenAssistCreateResp
     */
    @ApiOperation(value = "记录同屏辅助流水", notes = "记录同屏辅助流水")
    @PostMapping(value = "/screen/assist/record/create")
    public CaseScreenAssistCreateResp createScreenAssistRecord(@Valid @RequestBody CaseScreenAssistCreateReq req) {
        return caseScreenAssistService.tryCreateScreenAssistRecord(req);
    }

    /**
     * callId下同屏辅助流水校验
     *
     * @param req req
     * @return CaseScreenAssistCallIdCheckResp
     */
    @ApiOperation(value = "callId下同屏辅助流水校验", notes = "callId下同屏辅助流水校验")
    @PostMapping(value = "/screen/assist/record/callId/check")
    public CaseScreenAssistCallIdCheckResp checkCallIdHasScreenAssist(@Valid @RequestBody CaseScreenAssistCallIdCheckReq req) {
        return caseScreenAssistService.checkCallIdHasScreenAssist(req);
    }

    /**
     * 同屏辅助流水列表
     *
     * @param req req
     * @return PageResponse<CaseScreenAssistRecordListResp>
     */
    @ApiOperation(value = "同屏辅助流水列表", notes = "同屏辅助流水列表")
    @PostMapping(value = "/screen/assist/record/list")
    public PageResponse<CaseScreenAssistRecordListResp> listScreenAssistRecord(@Valid @RequestBody CaseScreenAssistRecordListReq req) {
        return caseScreenAssistService.listScreenAssistRecord(req);
    }


    /**
     * 计算是否催收达成
     * @param caseNumber caseNumber
     */
    @ApiOperation(value = "计算是否催收达成", notes = "计算是否催收达成")
    @GetMapping(value = "/calculate/collection/achieve")
    public void calculateCollectionAchieve(@RequestParam(value = "caseNumber") String caseNumber){
        caseInfoService.calculateCollectionAchieve(caseNumber);
    }

    /**
     * 计算是否催收达成
     * @param req req
     */
    @ApiOperation(value = "批量计算是否催收达成", notes = "批量计算是否催收达成")
    @PostMapping(value = "/calculate/collection/achieve/list")
    public void calculateCollectionAchieve(@RequestBody @Valid CollectionAchieveListReq req){
        caseInfoService.calculateCollectionAchieveList(req.getCaseNumbers());
    }

    /**
     * 协商还款自动计算信息查询接口
     *
     * @param req req
     * @return CommonResult<ConsultRepaymentAutoCalculateResp>
     */
    @PostMapping("/consult/repayment/autoCalculate")
    @ApiOperation("协商还款自动计算信息查询接口")
    public CommonResult<ConsultRepaymentAutoCalculateResp> calculateConsultRepayment(@Valid @RequestBody ConsultRepaymentAutoCalculateReq req) {
        return consultRepaymentService.calculateConsultRepayment(req);
    }

    /**
     * 协商还款新增
     *
     * @param req req
     * @return CommonResult<ConsultRepaymentAddResp
     */
    @ApiOperation("协商还款新增")
    @PostMapping("/consult/repayment/add")
    public CommonResult<ConsultRepaymentAddResp> addConsultRepayment(@Valid @RequestBody ConsultRepaymentAddReq req) {
        return consultRepaymentService.addConsultRepayment(req);
    }

    /**
     * 协商还款更新
     *
     * @param req req
     * @return CommonResult<ConsultRepaymentUpdateResp>
     */
    @ApiOperation("协商还款更新")
    @PostMapping("/consult/repayment/update")
    public CommonResult<ConsultRepaymentUpdateResp> updateConsultRepayment(@Valid @RequestBody ConsultRepaymentUpdateReq req) {
        return consultRepaymentService.updateConsultRepayment(req);
    }

    /**
     * 协商还款列表查询
     *
     * @param req req
     * @return CommonResult<PageResponse < ConsultRepaymentListResp>>
     */
    @ApiOperation("协商还款列表查询")
    @PostMapping("/consult/repayment/list")
    public CommonResult<PageResponse<ConsultRepaymentListResp>> listConsultRepayment(@Valid @RequestBody ConsultRepaymentListReq req) {
        return consultRepaymentService.listConsultRepayment(req);
    }

    /**
     * 协商还款详情查询
     *
     * @param req req
     * @return CommonResult<ConsultRepaymentGetResp>
     */
    @ApiOperation("协商还款详情")
    @PostMapping("/consult/repayment/get")
    public CommonResult<ConsultRepaymentGetResp> getConsultRepayment(@Valid @RequestBody ConsultRepaymentGetReq req) {
        return consultRepaymentService.getConsultRepayment(req);
    }


    /**
     * 一键外呼停催
     *
     * @param caseNumber caseNumber
     */
    @ApiOperation("一键外呼停催")
    @GetMapping("/multi/phoneStopCall")
    public void phoneStopCall(@RequestParam(value = "caseNumber") String caseNumber) {
         caseInfoService.phoneStopCall(caseNumber);
    }

    /**
     * 新增案件黑名单
     *
     * @param req req
     * @return CommonResult<BlackCaseAddResp>
     */
    @ApiOperation("新增案件黑名单")
    @PostMapping("/black/add")
    public CommonResult<BlackCaseAddResp> addBlackCase(@Valid @RequestBody BlackCaseAddReq req) {
        return caseInfoService.addBlackCase(req);
    }

    /**
     * 删除案件黑名单
     *
     * @param req req
     * @return CommonResult<BlackCaseDelResp>
     */
    @ApiOperation("删除案件黑名单")
    @PostMapping("/black/del")
    public CommonResult<BlackCaseDelResp> delBlackCase(@Valid @RequestBody BlackCaseDelReq req) {
        return caseInfoService.delBlackCase(req);
    }

    /**
     * 检查案件黑名单
     *
     * @param req req
     * @return CommonResult<BlackCaseCheckResp>
     */
    @ApiOperation("检查案件黑名单")
    @PostMapping("/black/check")
    public CommonResult<BlackCaseCheckResp> checkBlackCase(@Valid @RequestBody BlackCaseCheckReq req) {
        return caseInfoService.checkBlackCase(req);
    }

    /**
     * 匹配联系人
     *
     * @param req req
     * @return PersonalContactMatchResp
     */
    @ApiOperation(value = "匹配联系人", notes = "匹配联系人")
    @PostMapping(value = "/personalContact/match")
    public PersonalContactMatchResp matchPersonalContact(@Valid @RequestBody PersonalContactMatchReq req) {
        return caseInfoService.matchPersonalContact(req);
    }

    /**
     * 人工发起失联修复报送
     *
     * @param request 报送请求
     * @return 报送响应
     */
    @ApiOperation("人工发起失联修复报送")
    @PostMapping(value = "/lostContact/submit")
    public CommonResult<LostContactSubmitResponse> submitLostContact(@Valid @RequestBody LostContactSubmitRequest request) {
        // cn.caijiajia.collectionbase.enums.LostContactRepairStatus
        LostContactSubmitResponse lostContactSubmitResponse = caseInfoService.submitLostContact(request);
        return CommonResultUtil.success(lostContactSubmitResponse);
    }

    /**
     * 系统发起失联修复报送动作
     *
     * @param request 报送请求
     * @return 报送响应
     */
    @ApiOperation("系统发起失联修复报送动作")
    @PostMapping(value = "/lostContact/submit/action")
    public CommonResult<LostContactRepairActionResponse> submitLostContactAction(@Valid @RequestBody LostContactRepairActionRequest request) {
        try {
            LostContactRepairActionResponse response = caseInfoService.submitLostContactByAction(request);
            return CommonResultUtil.success(response);
        } catch (CjjException e) {
            return CommonResultUtil.fail(e.getCode(), e.getMessage());
        } catch (Exception e) {
            return CommonResultUtil.fail(ErrorResponseConstant.COMMON_CODE, e.getMessage());
        }
    }

}
