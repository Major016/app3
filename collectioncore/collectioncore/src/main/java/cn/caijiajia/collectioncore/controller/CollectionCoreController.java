package cn.caijiajia.collectioncore.controller;

import cn.caijiajia.collectioncore.common.req.AgentsAiCallTaskPushRequest;
import cn.caijiajia.collectioncore.common.req.AiBatchCallBackRequest;
import cn.caijiajia.collectioncore.common.req.AiCallCancelRequest;
import cn.caijiajia.collectioncore.common.req.AiCallSendRequest;
import cn.caijiajia.collectioncore.common.req.AiCallSendRequestV2;
import cn.caijiajia.collectioncore.common.req.AiCallTaskSaveRequest;
import cn.caijiajia.collectioncore.common.req.CallBackRequest;
import cn.caijiajia.collectioncore.common.req.CaseImportManualRequest;
import cn.caijiajia.collectioncore.common.req.CaseStopFeignRequest;
import cn.caijiajia.collectioncore.common.req.CaseStopInfoRequest;
import cn.caijiajia.collectioncore.common.req.CaseStopRemoveFeignRequest;
import cn.caijiajia.collectioncore.common.req.QualityOrderCreateReq;
import cn.caijiajia.collectioncore.common.req.cycle.AiBatchSmsCallbackDetail;
import cn.caijiajia.collectioncore.common.resp.AiCallSendResp;
import cn.caijiajia.collectioncore.common.resp.CaseImportManualResponse;
import cn.caijiajia.collectioncore.common.resp.CaseStopFeignResponse;
import cn.caijiajia.collectioncore.common.resp.CaseStopInfoResponse;
import cn.caijiajia.collectioncore.common.resp.QualitySelfParamResp;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.config.configuration.SwitchConfigs;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.service.aicall.CollectionCoreService;
import cn.caijiajia.collectioncore.service.aicall.DhAiCallService;
import cn.caijiajia.collectioncore.service.callback.AiCallCallBackService;
import cn.caijiajia.collectioncore.service.feign.AresFeignClient;
import cn.caijiajia.collectioncore.service.quality.QualityIllegalItemService;
import cn.caijiajia.collectioncore.service.quality.QualityOrderInfoService;
import cn.caijiajia.collectioncore.service.quality.QualitySelfParamService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/12 14:31
 */
@RestController
@Slf4j
@Api(tags = "外呼核心接口服务")
public class CollectionCoreController {

    @Autowired
    private CollectionCoreService collectionCoreService;
    @Autowired
    private QualityOrderInfoService qualityOrderInfoService;
    @Autowired
    private QualitySelfParamService selfParamService;

    @Autowired
    private AresFeignClient aresFeignClient;
    @Autowired
    private QualityIllegalItemService illegalItemService;
    @Autowired
    private DhAiCallService dhAiCallService;
    @Autowired
    private SwitchConfigs switchConfigs;
    @Autowired
    private AiCallCallBackService aiCallCallBackService;

    /**
     * 处理发送请求的端点
     * 该方法使用@PostMapping注解，表明它处理的是POST请求它接收一个JSON格式的请求体，
     * 该请求体被验证是否符合AiCallSendRequest类的规范如果验证通过，它将调用CollectionCoreService的send方法
     * 来处理发送请求，并将响应封装在ResultDto对象中
     *
     * @param aiCallSendReq 请求体，包含发送请求所需的所有信息，包括业务序列号、操作序列号、模板代码、用户ID、任务ID和案例编号
     * @return 返回一个ResultDto对象，其中包含对发送请求的响应
     */
    @PostMapping(value = "/send")
    @Deprecated
    public ResultDto send(@RequestBody @Validated AiCallSendRequest aiCallSendReq) {
        ResultDto resultDto = new ResultDto();
        AiCallSendResp aiCallSendResp = collectionCoreService.send(aiCallSendReq.getBizSerial(), aiCallSendReq.getActionSerial(), aiCallSendReq.getTemplateCode(), aiCallSendReq.getUid(), aiCallSendReq.getTaskId(), aiCallSendReq.getCaseNumber(),aiCallSendReq.getPhoneNumber());
        resultDto.setData(aiCallSendResp);
        return resultDto;
    }

    @PostMapping(value = "/save")
    public ResultDto save(@RequestBody AiCallTaskSaveRequest aiCallTaskSaveRequest) {
        return collectionCoreService.save(aiCallTaskSaveRequest.getBizSerial(), aiCallTaskSaveRequest.getActionSerial(), aiCallTaskSaveRequest.getTemplateCode(), aiCallTaskSaveRequest.getUid(), aiCallTaskSaveRequest.getTaskId(), aiCallTaskSaveRequest.getCaseNumber());
    }

    /**
     * 经办AI外呼任务推送接口
     * @param agentsAiCallTaskPushRequest
     * @return
     */
    @PostMapping(value = "/agentsAiCallTask/send")
    public ResultDto agentsAiCallTaskSend(@RequestBody @Validated AgentsAiCallTaskPushRequest agentsAiCallTaskPushRequest) {
        log.info("agentsAiCallTaskSend:{}",JSON.toJSONString(agentsAiCallTaskPushRequest));
        return collectionCoreService.agentsAiCallTaskSend(agentsAiCallTaskPushRequest);
    }

    /**
     * AI外呼批量回调接口，供应商调用，用于批量上传的外呼任务的话务结果回调
     *
     * @param aiBatchCallBackRequest
     * @return
     */
    @PostMapping(value = "/aicall/callback")
    public ResultDto aiCallback(@RequestBody @Validated AiBatchCallBackRequest aiBatchCallBackRequest) {
        return collectionCoreService.aiCallBack(aiBatchCallBackRequest.getCallDetails());
    }

    /**
     * AI外呼单条话务回调，供应商调用，用于单个外呼任务的话务结果回调
     *
     * @param callBackRequest 单条话务回调请求
     * @return 处理结果
     */
    @ApiOperation("AI外呼单条话务回调接口")
    @PostMapping(value = "/aicall/single/callback")
    public ResultDto aiSingleCallback(@RequestBody @Validated CallBackRequest callBackRequest) {
        return aiCallCallBackService.callBack(callBackRequest);
    }

    /**
     * AI转人工短信批量回调接口，供应商调用
     *
     * @param smsDetails
     * @return
     */
    @PostMapping(value = "/aicall/sms/callback")
    public ResultDto aiSmsCallback(@RequestBody @Validated List<AiBatchSmsCallbackDetail> smsDetails) {
        log.info("sms callback nums[{}]", CollectionUtils.isEmpty(smsDetails) ? 0 : smsDetails.size());
        return collectionCoreService.aiSmsCallBack(smsDetails);
    }

    @PostMapping(value = "/send/V2")
    public ResultDto sendV2(@RequestBody @Validated AiCallSendRequestV2 aiCallSendReq) {
        ResultDto resultDto = new ResultDto();
        if(switchConfigs.getDhAiCallV2ToV3Switch()){
            dhAiCallService.sendV3(aiCallSendReq);
            return resultDto;
        }
        AiCallSendResp aiCallSendResp = collectionCoreService.send(aiCallSendReq.getBizSerial(), aiCallSendReq.getActionSerial(), aiCallSendReq.getTemplateCode(), aiCallSendReq.getUid(), aiCallSendReq.getTaskId(), aiCallSendReq.getCaseNumber(),aiCallSendReq.getPhoneNumber());
        resultDto.setData(aiCallSendResp);
        return resultDto;
    }

    /**
     * 贷后AI外呼任务推送动作版本3
     * @param aiCallSendReq 请求参数
     * @return 接口调用结果
     */
    @PostMapping(value = "/send/V3")
    public ResultDto sendV3(@RequestBody @Validated AiCallSendRequestV2 aiCallSendReq) {
        dhAiCallService.sendV3(aiCallSendReq);
        return new ResultDto();
    }

    @PutMapping(value = "/cancel")
    public ResultDto cancel(@RequestBody AiCallCancelRequest aiCallCancelRequest) {
        return collectionCoreService.cancel(aiCallCancelRequest);
    }

    @ApiOperation("经营计划动作调用-创建质检单接口")
    @PostMapping(value = "/quality/createQualityOrder")
    public ResultDto createQualityOrder(@RequestBody @Validated QualityOrderCreateReq req) {
        ResultDto resultDto = new ResultDto();
        qualityOrderInfoService.createQualityOrder(req);
        return resultDto;
    }

    @ApiOperation("经营计划动作调用-自定义参数接口")
    @GetMapping(value = "/quality/querySelfParamList")
    public QualitySelfParamResp querySelfParamList() {
        return selfParamService.querySelfParamList();
    }

    @ApiOperation("经营计划动作调用-智催实时转人工")
    @PostMapping(value = "/caseImport/toManual")
    public ResultDto toManual(@Validated @RequestBody CaseImportManualRequest caseImportManualRequest) {
        log.info("toManual request[{}]", JSON.toJSONString(caseImportManualRequest));
        ResultDto resultDto = new ResultDto();
        try {
            CaseImportManualResponse caseImportManualResponse = aresFeignClient.toManual(caseImportManualRequest);
            log.info("toManual response[{}]", caseImportManualResponse == null ? null : JSON.toJSONString(caseImportManualResponse));
            resultDto.setData(caseImportManualResponse);
        } catch (Exception e) {
            log.error("toManual invoke error,caseImportManualRequest[{}]", JSON.toJSONString(caseImportManualRequest), e);
            resultDto.setCode(ErrorResponseConstant.EXTERNAL_CALL_FAILED_CODE);
            resultDto.setMessage(ErrorResponseConstant.EXTERNAL_CALL_FAILED_MSG);
        }
        return resultDto;
    }

    @ApiOperation("经营计划动作调用-ares案件停催")
    @PostMapping(value = "/caseStop/execute")
    public ResultDto caseStop(@RequestBody @Validated CaseStopFeignRequest request) {
        ResultDto resultDto = new ResultDto<>();
        try {
            request.setBizNo(request.getBizSerial());
            CaseStopFeignResponse caseStopFeignResponse = aresFeignClient.caseStop(request);
            log.info("ares_case_stop,result={}", caseStopFeignResponse);
            resultDto.setCode(caseStopFeignResponse.getCode());
            resultDto.setMessage(caseStopFeignResponse.getMessage());
            resultDto.setData(caseStopFeignResponse.getData());
        } catch (Exception e) {
            log.error("经营计划动作调用-ares案件解除停催异常,bizSerial={}", request.getBizSerial(), e);
            if (e instanceof CjjClientException) {
                CjjClientException cjjClientException = (CjjClientException) e;
                resultDto.setCode(cjjClientException.getCode());
                resultDto.setMessage(cjjClientException.getMessage());
            } else {
                resultDto.setCode(ErrorResponseConstant.EXTERNAL_CALL_FAILED_CODE);
                resultDto.setMessage(e.getMessage());
            }
        }
        return resultDto;
    }

    @ApiOperation("经营计划动作调用-ares查询停催案件信息")
    @PostMapping(value = "/caseStop/queryCaseStopInfo")
    public ResultDto queryCaseStopInfo(@RequestBody @Validated CaseStopInfoRequest request) {
        ResultDto resultDto = new ResultDto<>();
        try {
            CaseStopInfoResponse caseStopInfoResponse = aresFeignClient.queryCaseStopInfo(request);
            log.info("ares_query_case_stop_info,caseNumber={},result={}", request.getCaseNumber(), caseStopInfoResponse);
            resultDto.setData(caseStopInfoResponse);
        } catch (Exception e) {
            log.error("经营计划动作调用-ares查询停催案件信息异常,caseNumber={}", request.getCaseNumber(), e);
            if (e instanceof CjjClientException) {
                CjjClientException cjjClientException = (CjjClientException) e;
                resultDto.setCode(cjjClientException.getCode());
                resultDto.setMessage(cjjClientException.getMessage());
            } else {
                resultDto.setCode(ErrorResponseConstant.EXTERNAL_CALL_FAILED_CODE);
                resultDto.setMessage(e.getMessage());
            }
        }
        return resultDto;
    }

    @ApiOperation("经营计划动作调用-ares案件解除停催")
    @PostMapping(value = "/caseStopRemove/execute")
    public ResultDto caseStopRemove(@RequestBody @Validated CaseStopRemoveFeignRequest request) {
        ResultDto resultDto = new ResultDto<>();
        try {
            request.setBizNo(request.getBizSerial());
            CaseStopFeignResponse caseStopFeignResponse = aresFeignClient.caseStopRemove(request);
            log.info("ares_case_stop_remove,result={}", caseStopFeignResponse);
            resultDto.setCode(caseStopFeignResponse.getCode());
            resultDto.setMessage(caseStopFeignResponse.getMessage());
            resultDto.setData(caseStopFeignResponse.getData());
        } catch (Exception e) {
            log.error("经营计划动作调用-ares案件解除停催异常,bizSerial={}", request.getBizSerial(), e);
            if (e instanceof CjjClientException) {
                log.error("e.message={}", e.getMessage());
                CjjClientException cjjClientException = (CjjClientException) e;
                resultDto.setCode(cjjClientException.getCode());
                resultDto.setMessage(cjjClientException.getMessage());
            } else {
                resultDto.setCode(ErrorResponseConstant.EXTERNAL_CALL_FAILED_CODE);
                resultDto.setMessage(e.getMessage());
            }
        }
        return resultDto;
    }

    @ApiOperation("bpm调用-违规参数接口")
    @GetMapping(value = "/quality/illegalLevel")
    public List<Object> illegalLevel() {
        return illegalItemService.illegalLevel();
    }
}
