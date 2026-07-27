package cn.caijiajia.collectioncore.service.callback.cycle;

import cn.caijiajia.collectioncore.common.req.cycle.CycleAsrDoneRequest;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.domain.enums.cycle.CycleQualityTypeEnum;
import cn.caijiajia.collectioncore.domain.enums.cycle.CycleStatusStringEnum;
import cn.caijiajia.collectioncore.service.callback.CallBackService;
import cn.caijiajia.collectioncore.service.cycle.QualityCallbackService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * @author andone1024
 * @date 2022/7/5
 * description: 循环asr回调
 */
@Service
@Slf4j
public class CycleAsrCallBackHandler implements CallBackService {

    @Autowired
    private QualityCallbackService qualityCallbackService;

    @Override
    public ResultDto<Object> callBack(String messageBody) {
        log.info("cycle asr callBack messageBody:{}", messageBody);
        CycleAsrDoneRequest asrDoneRequest=null;
        try {
            asrDoneRequest = JSON.parseObject(messageBody, CycleAsrDoneRequest.class);
        }catch (Exception e){
            log.warn("cycle asr callBack messageBody JSON parse exception,body:{}",messageBody);
            return new ResultDto<>(1001,"消息体json结构或字段不正确");
        }

        String sourceId = asrDoneRequest.getSource_id();
        if(StringUtils.isBlank(sourceId)){
            log.warn("sourceId is blank");
            return new ResultDto<>(1002,"字段数据缺失，请检查请求参数");
        }
        CycleStatusStringEnum asrResultStatus = Boolean.TRUE.equals(asrDoneRequest.getStatus()) ? CycleStatusStringEnum.SUCCESS : CycleStatusStringEnum.FAIL;
        CycleStatusStringEnum queryResultStatus = Boolean.TRUE.equals(asrDoneRequest.getStatus()) ? CycleStatusStringEnum.INIT : CycleStatusStringEnum.NEEDLESS;

        Long callbackLogId = qualityCallbackService.saveLogAndUpdateOrder(sourceId,null,asrResultStatus,null,null,queryResultStatus, CycleQualityTypeEnum.ASR);

        if (Boolean.TRUE.equals(asrDoneRequest.getStatus())) {
            //asr识别成功，异步去查询asr结果
            qualityCallbackService.queryAsrResult(sourceId, callbackLogId);
        }
        return new ResultDto<>();
    }



}
