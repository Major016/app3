package cn.caijiajia.collectioncore.controller.cycle;

import cn.caijiajia.collectioncore.common.req.cycle.CompensationQualityResultRequest;
import cn.caijiajia.collectioncore.common.req.cycle.CycleAsrDoneRequest;
import cn.caijiajia.collectioncore.common.req.cycle.QualityDoneRequest;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.domain.enums.cycle.CycleCallBackTypeEnum;
import cn.caijiajia.collectioncore.domain.enums.cycle.CycleQualityTypeEnum;
import cn.caijiajia.collectioncore.domain.enums.cycle.CycleStatusStringEnum;
import cn.caijiajia.collectioncore.job.cycle.QualityComponentMqJob;
import cn.caijiajia.collectioncore.service.cycle.QualityCallbackService;
import cn.caijiajia.collectioncore.service.cycle.QualityResultService;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;


@RestController
@RequestMapping("/cycle")
@Api(tags = "循环质检结果")
@Slf4j
public class QualityResultController {

    @Autowired
    private QualityCallbackService qualityCallbackService;
    @Autowired
    private QualityResultService qualityResultService;
    @Autowired
    private QualityComponentMqJob qualityComponentMqJob;

    @PostMapping("/compensation/quality-result")
    @ApiOperation(value = "调用循环1.0质检结果接口补偿遗漏未回调的质检结果")
    public ResultDto compensationQualityResult(@RequestBody CompensationQualityResultRequest req) {
        ResultDto<Object> resultDto = new ResultDto<>();
        log.info("compensationQualityResult req:{}", JSON.toJSONString(req));

        String[] source_ids;
        try {
            source_ids = req.getSourceIds().split(",");
        } catch (Exception e) {
            log.error("externalData.split error", e);
            return new ResultDto(1001,"请求参数格式不正确");
        }

        log.info("compensationQualityResult 需补偿流水去重前:{}条", source_ids.length);
        Set<String> sourceIdSet = new HashSet<>(Arrays.asList(source_ids));
        log.info("compensationQualityResult 需补偿流水去重后:{}条", sourceIdSet.size());
        new Thread(() -> sourceIdSet.forEach(this::compensateQualityResult)).start();
        return resultDto;
    }

    private void compensateQualityResult(String sourceId) {
        try {
            //模拟循环质检(人工)回调
            Long callbackLogId = qualityCallbackService.saveLogAndUpdateOrder(sourceId, sourceId, null, null, Boolean.TRUE, CycleStatusStringEnum.INIT, CycleQualityTypeEnum.MANUAL);
            qualityResultService.handleQualityResult(sourceId, callbackLogId, CycleQualityTypeEnum.MANUAL);
        } catch (Exception e) {
            log.info("source_id:{} 获取循环人工质检结果失败，异常信息", sourceId, e);
        }
    }


    @PostMapping("/asr/callback")
    @ApiOperation(value = "提供给循环作为asr结果回调接口")
    public ResultDto asrCallback(@RequestBody @Validated CycleAsrDoneRequest req) {
        log.info("CycleAsrDoneRequest req:{}", JSON.toJSONString(req));
        CycleStatusStringEnum asrResultStatus = Boolean.TRUE.equals(req.getStatus()) ? CycleStatusStringEnum.SUCCESS : CycleStatusStringEnum.FAIL;
        CycleStatusStringEnum queryResultStatus = Boolean.TRUE.equals(req.getStatus()) ? CycleStatusStringEnum.INIT : CycleStatusStringEnum.NEEDLESS;

        Long callbackLogId = qualityCallbackService.saveLogAndUpdateOrder(req.getSource_id(),null,asrResultStatus,null,null,queryResultStatus, CycleQualityTypeEnum.ASR);

        if (Boolean.TRUE.equals(req.getStatus())) {
            //asr识别成功，异步去查询asr结果
            qualityCallbackService.queryAsrResult(req.getSource_id(), callbackLogId);
        }
        return new ResultDto<>();
    }

    @PostMapping("/quality/callback")
    @ApiOperation(value = "提供给循环作为质检结果回调接口")
    public ResultDto qualityCallback(@RequestBody @Validated QualityDoneRequest req) {
        log.info("QualityDoneRequest req:{}", JSON.toJSONString(req));
        String event_type = req.getEvent_type();
        QualityDoneRequest.QualityData data = req.getData();
        String sourceId = data.getSource_id();
        String checklist_id = data.getChecklist_id();

        if ("NULL".equalsIgnoreCase(checklist_id)) {
            log.warn("checklist_id is not valid ");
            throw new RuntimeException("checklist_id is not valid");
        }

        //循环2.0升级。双方约定回调都是AI质检成功，即aiParseResult 固定为CycleStatusStringEnum.SUCCESS状态
        CycleStatusStringEnum aiParseResult = CycleCallBackTypeEnum.QUALITY_GROUP_RESULT_AUTO.getCode().equals(event_type) ? CycleStatusStringEnum.SUCCESS : null;

        Boolean isManual = CycleCallBackTypeEnum.QUALITY_GROUP_RESULT_HM.getCode().equals(event_type) ? Boolean.TRUE : null;

        CycleQualityTypeEnum callbackType = CycleCallBackTypeEnum.QUALITY_GROUP_RESULT_AUTO.getCode().equals(event_type) ? CycleQualityTypeEnum.AI : CycleQualityTypeEnum.MANUAL;


        Long logId = qualityCallbackService.saveLogAndUpdateOrder(sourceId, checklist_id, null, aiParseResult, isManual , CycleStatusStringEnum.INIT, callbackType);
        //异步查询质检结果
        qualityCallbackService.queryQualityResult(sourceId,checklist_id, logId, callbackType);
        return new ResultDto<>();
    }


    @PostMapping("/quality/compensate")
    @ApiOperation(value = "质检未推送补偿接口")
    public ResultDto compensate(@RequestParam String externalData) {
        log.info("compensate req:{}", JSON.toJSONString(externalData));
        qualityComponentMqJob.execute(externalData);
        return new ResultDto<>();
    }

}
