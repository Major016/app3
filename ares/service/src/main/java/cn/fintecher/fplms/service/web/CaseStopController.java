package cn.fintecher.fplms.service.web;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.constant.DistributedLockConstant;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.request.CaseStopFeignRequest;
import cn.fintecher.fplms.common.model.request.CaseStopRemoveFeignRequest;
import cn.fintecher.fplms.common.model.response.CaseStopFeignResponse;
import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import cn.fintecher.fplms.service.model.request.CaseStopInfoRequest;
import cn.fintecher.fplms.service.model.request.PorecastNotifyRequest;
import cn.fintecher.fplms.service.model.request.StopCollectionFeignRequest;
import cn.fintecher.fplms.service.model.response.CaseStopInfoResponse;
import cn.fintecher.fplms.service.model.response.StopCollectionFeignResponse;
import cn.fintecher.fplms.service.service.CasePauseActiveService;
import cn.fintecher.fplms.service.service.CaseStopService;
import cn.fintecher.fplms.service.service.ConstantConfigService;
import cn.fintecher.fplms.service.service.enums.StopTypeEnum;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Author: jian.li
 * @Description: 催收执行页的ControllercaseFollowupRecord
 * @Date 2018/9/29
 */
@RestController
@RequestMapping("/api/caseStopService")
@Api(value = "案件执行页操作")
public class CaseStopController {
    private static final Logger logger = LoggerFactory.getLogger(CaseStopController.class);


    @Autowired
    private CaseStopService caseStopService;
    @Resource
    private CasePauseActiveService casePauseActiveService;

    @Autowired
    private ConstantConfigService constantConfigService;

    @Autowired
    private DistributedLock distributedLock;

    /**
     * 历史原因，不是完整的停催功能，慎用，完整的接口为:CasePauseActiveController#casePauseActive
     *
     * @param map
     * @return
     */
    @ApiOperation(value = "手工停呼（客户）接口", notes = "手工停呼（客户）接口")
    @PostMapping(value = "/caseStop")
    public ResponseEntity<Map<String, String>> caseStop(@RequestBody Map<String, List<String>> map) {
        logger.info("REST request to query caseStop");
        /*
         * STOP_BY_CUST 客户停催
         * STOP_BY_PHONE 手机停催
         * STOP_BY_MANUAL 手工停催
         * STOP_BY_PROMISE PTP停催
         * */
        Map<String, String> page = caseStopService.caseStop(map.get("caseNumberList"), null, "STOP_BY_MANUAL");
        return ResponseEntity.ok().body(page);
    }

    @ApiOperation(value = "补推名单", notes = "补推名单")
    @PostMapping(value = "/extrapushList")
    public ResponseEntity<Map<String, String>> extrapushList(@ApiIgnore @CurrentOperator UserModel userModel) {
        logger.info("REST request to query extrapushList");
        caseStopService.extrapushList(userModel);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "补推名单回调", notes = "补推名单回调")
    @PostMapping(value = "/extrapushNotify")
    public ResponseEntity<Map<String, String>> extrapushNotify(@RequestBody @Valid PorecastNotifyRequest porecastNotifyRequest) {
        logger.info("REST request to query porecastNotifyRequest");
        //type 1 客户 2 电话
        Map<String, String> page = caseStopService.extrapushNotify(porecastNotifyRequest);
        return ResponseEntity.ok().body(page);
    }

    @ApiOperation(value = "执行停催-内部调用接口", notes = "执行停催")
    @PostMapping(value = "/feign/caseStop")
    public ResponseEntity<CaseStopFeignResponse> caseStopForFeign(@RequestBody @Validated CaseStopFeignRequest request) {
        // 校验停催类型
        StopTypeEnum stopTypeEnum = StopTypeEnum.findByType(request.getStopType());
        // 校验联系人id和联系人值
        if (Objects.equals(stopTypeEnum, StopTypeEnum.PHONE) || Objects.equals(stopTypeEnum, StopTypeEnum.SMS)) {
            if (Objects.isNull(request.getContId()) && StringUtils.isBlank(request.getContValue())) {
                return ResponseEntity.ok(new CaseStopFeignResponse(201, "联系人id或联系人值不能为空"));
            }
        }
        // 校验caseNumber和uid
        if (Objects.equals(stopTypeEnum, StopTypeEnum.CASE)) {
            if (StringUtils.isBlank(request.getCaseNumber()) && StringUtils.isBlank(request.getUid())) {
                return ResponseEntity.ok(new CaseStopFeignResponse(201, "客户号或uid不能为空"));
            }
        }
        // 校验停催原因&停催天数
        CaseStopFeignResponse response = casePauseActiveService.isStopDaysError(request);
        if (response != null) {
            return ResponseEntity.ok(response);
        }
        // 校验申请号
        if (Objects.equals(stopTypeEnum, StopTypeEnum.CASE)) {
            if (StringUtils.isBlank(request.getApplyNo())) {
                return ResponseEntity.ok(new CaseStopFeignResponse(203, "案件停催时必须传入申请号"));
            }
            if (StringUtils.isBlank(request.getApproveUserName()) || StringUtils.isBlank(request.getApproveRealName())) {
                return ResponseEntity.ok(new CaseStopFeignResponse(210, "案件停催时必须审批人信息"));
            }
        }
        CaseStopFeignResponse caseStopFeignResponse = caseStopService.caseStopForFeign(request);
        return ResponseEntity.ok().body(caseStopFeignResponse);
    }


    @ApiOperation(value = "停催解除-内部调用接口", notes = "停催解除")
    @PostMapping(value = "/feign/caseStopRemove")
    public ResponseEntity<CaseStopFeignResponse> caseStopRemove(@RequestBody @Validated CaseStopRemoveFeignRequest request) {
        if (Objects.equals(StopTypeEnum.CASE.getType(), request.getStopType())) {
            if (StringUtils.isBlank(request.getCaseNumber()) && StringUtils.isBlank(request.getUid())) {
                return ResponseEntity.ok(new CaseStopFeignResponse(203, "案件解除停催时必须传入caseNumber或uid"));
            }
            if (StringUtils.isBlank(request.getApplyNo())) {
                return ResponseEntity.ok(new CaseStopFeignResponse(203, "案件解除停催时必须传入申请号"));
            }
            if (StringUtils.isBlank(request.getApproveUserName()) || StringUtils.isBlank(request.getApproveRealName())) {
                return ResponseEntity.ok(new CaseStopFeignResponse(210, "案件解除停催时必须审批人信息"));
            }
        }

        if (Objects.equals(StopTypeEnum.PHONE.getType(), request.getStopType()) || Objects.equals(StopTypeEnum.SMS.getType(), request.getStopType())) {
            if (Objects.isNull(request.getContId()) && StringUtils.isBlank(request.getContValue())) {
                return ResponseEntity.ok(new CaseStopFeignResponse(203, "电话或短信解除停催时必须传入手机号或联系人id"));
            }
        }

        // 校验停催枚举
        List<ConstantConfig> reasonList = constantConfigService.findByParentCode("stopUrgingReason");
        if (StringUtils.isNotBlank(request.getReason()) && !CollectionUtils.isEmpty(reasonList) &&
                !(reasonList.stream().map(ConstantConfig::getParamCode).collect(Collectors.toList())).contains(request.getReason())) {
            return ResponseEntity.ok(new CaseStopFeignResponse(202, "停催原因枚举值错误"));
        }

        return ResponseEntity.ok().body(caseStopService.caseStopRemoveForFeign(request));
    }

    @ApiOperation(value = "查询停催记录-内部调用接口", notes = "查询停催记录")
    @PostMapping(value = "/feign/queryStopInfo")
    public List<StopCollectionFeignResponse> queryStopInfo(@Validated @RequestBody StopCollectionFeignRequest request) {
        // 校验入参
        if (StringUtils.isBlank(request.getUid()) && StringUtils.isBlank(request.getContValue())) {
            throw new CjjClientException(402, 402, "uid与contValue至少传入一项");
        }
        // 校验停催类型
        return caseStopService.queryStopInfoForFeign(request);
    }

    /**
     * 按案件号查询当前停催信息
     *
     * @param request 查询参数
     * @return 停催信息
     */
    @ApiOperation(value = "按案件号查询当前停催信息", notes = "按案件号查询当前停催信息")
    @PostMapping(value = "/feign/queryCaseStopInfo")
    public CaseStopInfoResponse queryCaseStopInfo(@Validated @RequestBody CaseStopInfoRequest request) {
        return caseStopService.queryCaseStopInfoByCaseNumber(request.getCaseNumber());
    }

}
