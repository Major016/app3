package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.model.request.CaseApplyAgentRequest;
import cn.fintecher.fplms.service.model.request.CaseCancelQueryInfoRequest;
import cn.fintecher.fplms.service.model.response.CaseApplyAgentQueryInfoResponse;
import cn.fintecher.fplms.service.model.response.CaseApplyAgentResponse;
import cn.fintecher.fplms.service.service.CaseApplyAgentService;
import com.alibaba.fastjson.JSONArray;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.text.SimpleDateFormat;

/**
 * @Author: yuxiaobo
 * @Date: 2021-02-25 10:46
 * @Description: 退按申请记录
 */
@Slf4j
@RestController
@RequestMapping("/api/caseApplyAgentController")
@Api(value = "案件申请代理经办人")
public class CaseApplyAgentController {

    private final CaseApplyAgentService caseApplyAgentService;

    public CaseApplyAgentController(CaseApplyAgentService caseApplyAgentService) {
        this.caseApplyAgentService = caseApplyAgentService;
    }

    @ApiOperation(value = "案件获取经办人", notes = "案件获取经办人")
    @GetMapping(value = "/caseAgentAllUser")
    public ResponseEntity<CaseApplyAgentResponse> caseAgentAllUser(@ApiIgnore @CurrentOperator UserModel userModel) {
        CaseApplyAgentResponse caseApplyAgentResponse = caseApplyAgentService.getAllUser(userModel);
        log.info("操作人:{},操作人角色ID:{},所有同角色用户:{}"
                , userModel.getUserName()
                , JSONArray.toJSONString(userModel.getRoleIds())
                , JSONArray.toJSONString(caseApplyAgentResponse.getHandlerCodeList()));
        return ResponseEntity.ok().body(caseApplyAgentResponse);
    }

    @ApiOperation(value = "案件申请代理经办人审核页面", notes = "案件申请代理经办人审核页面")
    @PostMapping(value = "/caseAgentInfo")
    public ResponseEntity<CaseApplyAgentQueryInfoResponse> caseApplyAgentQueryInfoResponse(@RequestBody @Valid CaseCancelQueryInfoRequest caseCancelQueryInfoRequest,
                                                                                           @ApiIgnore @CurrentOperator UserModel userModel) {
        CaseApplyAgentQueryInfoResponse caseApplyAgentQueryInfoResponse = caseApplyAgentService.caseApplyAgentQueryInfoResponse(caseCancelQueryInfoRequest, userModel);
        log.info("案件申请代理经办人审核页面,客户:{},的案件号:{}经办人:{}申请代理经办人:{},申请截止时间到:{},申请原因:{},"
                , caseApplyAgentQueryInfoResponse.getCustomerName()
                , caseApplyAgentQueryInfoResponse.getCaseNumber()
                , caseApplyAgentQueryInfoResponse.getHandlerName()
                , caseApplyAgentQueryInfoResponse.getCurrentAgentName()
                , caseApplyAgentQueryInfoResponse.getLeaveDueDate()
                , caseApplyAgentQueryInfoResponse.getApplyDescription());
        return ResponseEntity.ok().body(caseApplyAgentQueryInfoResponse);
    }

    @ApiOperation(value = "案件申请代理经办人", notes = "案件申请代理经办人")
    @PostMapping(value = "/caseApplyAgent")
    public ResponseEntity<Void> caseApplyAgent(@RequestBody @Valid CaseApplyAgentRequest caseApplyAgentRequest
            , @ApiIgnore @CurrentOperator UserModel userModel) {
        log.info("接受到案件:{},案件类型:{}经办人:{}申请代理人:{}截止时间到:{},申请理由:{}"
                , caseApplyAgentRequest.getCaseNumber()
                , caseApplyAgentRequest.getApplyCategory()
                , userModel.getHandCode()
                , caseApplyAgentRequest.getCurrentAgentCode()
                , caseApplyAgentRequest.getLeaveDueDate()
                , caseApplyAgentRequest.getApplyDescription());
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "案件代理经办人提示", notes = "案件代理经办人提示")
    @PostMapping(value = "/caseApplyAgentTip")
    public ResponseEntity<CaseApplyAgentQueryInfoResponse> caseApplyAgentTipResponse(@RequestBody @Valid CaseCancelQueryInfoRequest caseCancelQueryInfoRequest,
                                                                                     @ApiIgnore @CurrentOperator UserModel userModel) {
        CaseApplyAgentQueryInfoResponse caseApplyAgentQueryInfoResponse = caseApplyAgentService.caseApplyAgentQueryInfoResponse(caseCancelQueryInfoRequest, userModel);
        log.info("案件申请代理经办人审核页面,客户:{},的案件号:{}经办人:{}申请代理经办人:{},申请截止时间到:{},申请原因:{},"
                , caseApplyAgentQueryInfoResponse.getCustomerName()
                , caseApplyAgentQueryInfoResponse.getCaseNumber()
                , caseApplyAgentQueryInfoResponse.getHandlerName()
                , caseApplyAgentQueryInfoResponse.getCurrentAgentName()
                , caseApplyAgentQueryInfoResponse.getLeaveDueDate()
                , caseApplyAgentQueryInfoResponse.getApplyDescription());
        String stringBuilder = caseApplyAgentQueryInfoResponse.getHandlerName() +
                "委托你在" + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(caseApplyAgentQueryInfoResponse.getLeaveDueDate()) +
                "前为此案件的代理经办人催收此案件.";
        caseApplyAgentQueryInfoResponse.setPageTipContent(stringBuilder);
        return ResponseEntity.ok().body(caseApplyAgentQueryInfoResponse);
    }
}
