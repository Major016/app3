package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.constant.DistributedLockConstant;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.MyBeanUtils;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.CasePauseActiveResponse;
import cn.fintecher.fplms.service.model.response.PersonalContactStopCheckResp;
import cn.fintecher.fplms.service.model.response.PersonalContactStopThirdResp;
import cn.fintecher.fplms.service.service.CasePauseActiveService;
import cn.fintecher.fplms.service.service.enums.StopApplyCategory;
import cn.fintecher.fplms.service.utils.StopUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author: yuxiaobo
 * @Date: 2021-02-25 10:46
 * @Description:
 */
@Slf4j
@RestController
@RequestMapping("/api/caseOperatorPage")
@Api(value = "案件停催激活")
public class CasePauseActiveController {
    private static final Logger LOGGER = LoggerFactory.getLogger(CasePauseActiveController.class);

    @Resource
    private CasePauseActiveService casePauseActiveService;
    @Resource
    private DistributedLock distributedLock;

    /**
     * 联系人停催校验
     *
     * @param req       请求
     * @param userModel 登陆用户
     * @return PersonalContactStopCheckResp
     */
    @ApiOperation(value = "联系人停催校验", notes = "联系人停催校验")
    @PostMapping(value = "/personalContact/stop/check")
    public ResponseEntity<PersonalContactStopCheckResp> checkPersonalNumberPauseActive(@Valid @RequestBody PersonalContactStopCheckReq req
            , @ApiParam(hidden = true) @CurrentOperator UserModel userModel) {
        PersonalContactStopCheckResp resp = casePauseActiveService.checkPersonalNumberPauseActive(req);
        return ResponseEntity.ok().body(resp);
    }

    @ApiOperation(value = "客户、短信和电话停催和解除停催", notes = "客户、短信和电话停催和解除停催")
    @PostMapping(value = "/stopAndReleaseOperator")
    public ResponseEntity<Map<String, Object>> casePauseActive(@RequestBody @Valid CasePauseActiveRequest casePauseActiveRequest
            , @ApiIgnore @CurrentOperator UserModel userModel) {
        Map<String, Object> map =new HashMap<>();
        try {
            //单个停催
            if(null==casePauseActiveRequest.getCaseNumberList()){
                map = this.tryCasePauseActive(casePauseActiveRequest, userModel);
            }else{
                //对批量停催解除的进行案件去重
                casePauseActiveRequest.setCaseNumberList(casePauseActiveRequest.getCaseNumberList().stream().distinct().collect(Collectors.toList()));
                //批量解除
                for (int i = 0; i < casePauseActiveRequest.getCaseNumberList().size(); i++) {
                    CasePauseActiveRequest casePauseActiveRequest1 = new CasePauseActiveRequest();
                    MyBeanUtils.copyProperties(casePauseActiveRequest, casePauseActiveRequest1);
                    casePauseActiveRequest1.setCaseNumber(casePauseActiveRequest.getCaseNumberList().get(i));
                    if(null!=casePauseActiveRequest.getApplyReasonList()){
                        casePauseActiveRequest1.setApplyReason(casePauseActiveRequest.getApplyReasonList().get(i));
                    }
                    map = this.tryCasePauseActive(casePauseActiveRequest1, userModel);
                }
            }
        }catch (Exception e){
            log.error("stop error", e);
            map.put("result","201");
            map.put("description",e.getMessage());
        }
        return ResponseEntity.ok().body(map);
    }

    /**
     * 停催
     *
     * @param req       停催请求
     * @param userModel 当前用户
     * @return 处理结果
     */
    private Map<String, Object> tryCasePauseActive(CasePauseActiveRequest req, UserModel userModel) {
        // 客户号
        String caseNumber = req.getCaseNumber();
        // 停催类型
        String applyCategory = req.getApplyCategory();
        // 加锁
        StopApplyCategory stopApplyCategory = StopApplyCategory.findByCode(applyCategory);
        if (stopApplyCategory == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.UN_SUPPORT_OPERATION_TYPE_MSG);
        }
        String key = DistributedLockConstant.ARES_CASE_STOP_LOCK + caseNumber + stopApplyCategory.getStopType();
        boolean isLock = distributedLock.tryLockV1(key, -1, -1);
        if (!isLock) {
            // 锁失败
            // 租户
            String tenantCode = userModel.getSelectTenantCode();
            // 提示语
            String msg = "当前案件正在" + StopUtil.getStopOrMediateMsg(tenantCode) + "中，请稍后重试！";
            Map<String, Object> resultMap = new HashMap<>(2);
            resultMap.put("result", "201");
            resultMap.put("description", msg);
            return resultMap;
        }
        try {
            return casePauseActiveService.casePauseActive(req, userModel);
        } finally {
            distributedLock.unlock(key);
        }
    }


    @ApiOperation(value = "案件停催激活审核信息查询", notes = "案件停催激活审核信息查询")
    @GetMapping(value = "/getCasePauseActiveInfo")
    public ResponseEntity<CasePauseActiveResponse> getCasePauseActiveInfo(
            @Valid CasePauseActiveQueryInfoRequest casePauseActiveQueryInfoRequest
            , @ApiIgnore @CurrentOperator UserModel userModel) {
        CasePauseActiveResponse casePauseActiveInfo = casePauseActiveService.getCasePauseInfo(casePauseActiveQueryInfoRequest, userModel);
        LOGGER.info("casePauseActiveInfo:{}", casePauseActiveInfo);
        return ResponseEntity.ok().body(casePauseActiveInfo);
    }

    @ApiOperation(value = "案件停催激活检查", notes = "案件停催激活检查")
    @GetMapping(value = "/checkCasePauseActive")
    public ResponseEntity<CasePauseActiveResponse> checkCasePauseActive(
            @Valid CasePauseActiveCheckRequest casePauseActiveCheckRequest
            , @ApiIgnore @CurrentOperator UserModel userModel) {
        log.info("casePauseActiveInfo:{}", casePauseActiveCheckRequest);
        CasePauseActiveResponse casePauseActiveResponse = casePauseActiveService.checkCasePause(casePauseActiveCheckRequest, userModel);
        log.info("casePauseActiveInfo:{}", casePauseActiveResponse);
        return ResponseEntity.ok().body(casePauseActiveResponse);
    }

    @ApiOperation("委外作业-个人案件池-工作台-联系人-停催三方联系人")
    @PostMapping(value = "/outer/personal/stop/third")
    public CommonResult<PersonalContactStopThirdResp> outerPersonalStopThird(@Valid @RequestBody PersonalContactStopThirdReq req, @ApiIgnore @CurrentOperator UserModel userModel) {
        casePauseActiveService.caseStopThird(req, userModel);
        return CommonResultUtil.success();
    }

    @ApiOperation("委外作业-团队案件池-工作台-联系人-停催三方联系人")
    @PostMapping(value = "/outer/team/stop/third")
    public CommonResult<PersonalContactStopThirdResp> outerTeamStopThird(@Valid @RequestBody PersonalContactStopThirdReq req, @ApiIgnore @CurrentOperator UserModel userModel) {
        casePauseActiveService.caseStopThird(req, userModel);
        return CommonResultUtil.success();
    }

    @ApiOperation("电催作业-个人案件池-工作台-联系人-停催三方联系人")
    @PostMapping(value = "/tel/personal/stop/third")
    public CommonResult<PersonalContactStopThirdResp> telPersonalStopThird(@Valid @RequestBody PersonalContactStopThirdReq req, @ApiIgnore @CurrentOperator UserModel userModel) {
        casePauseActiveService.caseStopThird(req, userModel);
        return CommonResultUtil.success();
    }

    @ApiOperation("电催作业-团队案件池-工作台-联系人-停催三方联系人")
    @PostMapping(value = "/tel/team/stop/third")
    public CommonResult<PersonalContactStopThirdResp> telTeamStopThird(@Valid @RequestBody PersonalContactStopThirdReq req, @ApiIgnore @CurrentOperator UserModel userModel) {
        casePauseActiveService.caseStopThird(req, userModel);
        return CommonResultUtil.success();
    }

    @ApiOperation("综合管理-综合查询-工作台-联系人-停催三方联系人")
    @PostMapping(value = "/synthesize/stop/third")
    public CommonResult<PersonalContactStopThirdResp> synthesizeStopThird(@Valid @RequestBody PersonalContactStopThirdReq req, @ApiIgnore @CurrentOperator UserModel userModel) {
        casePauseActiveService.caseStopThird(req, userModel);
        return CommonResultUtil.success();
    }

}
