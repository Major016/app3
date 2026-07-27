package cn.caijiajia.collectioncore.service.callback.cycle;

import cn.caijiajia.collectioncore.common.req.cycle.QualityDoneRequest;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.domain.enums.cycle.CycleCallBackTypeEnum;
import cn.caijiajia.collectioncore.domain.enums.cycle.CycleQualityTypeEnum;
import cn.caijiajia.collectioncore.domain.enums.cycle.CycleStatusStringEnum;
import cn.caijiajia.collectioncore.service.callback.CallBackService;
import cn.caijiajia.collectioncore.service.cycle.QualityCallbackService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;


/**
 * @author andone1024
 * @date 2022/10/31
 * description: 循环系统质检结果完成通知处理类
 */
@Service
@Slf4j
public class CycleQualityDoneCallBackHandler implements CallBackService {

    @Autowired
    private QualityCallbackService qualityCallbackService;

    @Override
    public ResultDto<Object> callBack(String messageBody) {
        log.info("cycle quality callback messageBody:{}", messageBody);
        QualityDoneRequest qualityDoneRequest = null;
        try {
            qualityDoneRequest = JSON.parseObject(messageBody, QualityDoneRequest.class);
        }catch (Exception e){
            log.warn("cycle quality callback messageBody JSON parse exception,body:{}",messageBody);
            return new ResultDto<>(1001,"消息体json结构或字段不正确");
        }
        QualityDoneRequest.QualityData data = qualityDoneRequest.getData();
        String event_type = qualityDoneRequest.getEvent_type();
        if (Objects.isNull(data) || StringUtils.isBlank(event_type)) {
            log.warn("data or event_type is null");
            return new ResultDto<>(1002,"字段数据缺失，请检查请求参数");
        }
        String sourceId = data.getSource_id();
        String checklist_id = data.getChecklist_id();

        if (StringUtils.isBlank(sourceId) || StringUtils.isBlank(checklist_id) || "NULL".equalsIgnoreCase(checklist_id)) {
            log.warn("sourceId or checklist_id is null");
            return new ResultDto<>(1002,"字段数据缺失，请检查请求参数");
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


}
