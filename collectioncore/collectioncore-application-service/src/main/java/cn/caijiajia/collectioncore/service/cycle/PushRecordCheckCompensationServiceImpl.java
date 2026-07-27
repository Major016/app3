package cn.caijiajia.collectioncore.service.cycle;


import cn.caijiajia.collectioncore.common.req.cycle.PushQualityOrderRequest;
import cn.caijiajia.collectioncore.common.req.cycle.UploadRecordingRequest;
import cn.caijiajia.collectioncore.common.resp.cycle.ExternalCallCompensationLogResp;
import cn.caijiajia.collectioncore.config.structmap.cycle.PushQualityOrderStructMapper;
import cn.caijiajia.collectioncore.domain.enums.cycle.QualityDataTypeEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.PushQualityOrder;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;


/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/07/15
 */
@Slf4j
@Service
public class PushRecordCheckCompensationServiceImpl extends AbstractXunHuanCompensationService {

    @Autowired
    private PushQualityOrderService pushQualityOrderService;

    @Autowired
    private PushQualityOrderStructMapper pushQualityOrderStructMapper;

    @Override
    public boolean process(ExternalCallCompensationLogResp data) {
        String param = data.getParam();
        PushQualityOrderRequest pushQualityOrderRequest = JSON.parseObject(param, PushQualityOrderRequest.class);
        log.info("compensation pushRecordingCheck request body:[{}]", JSON.toJSONString(pushQualityOrderRequest));
        String callId = pushQualityOrderRequest.getCallId();
        String source = pushQualityOrderRequest.getSource();
        PushQualityOrder pushQualityOrder = pushQualityOrderStructMapper.mapPushQualityOrder(pushQualityOrderRequest);
        Map<String, String> userDefinedValues = pushQualityOrderRequest.getUserDefinedValues();
        userDefinedValues.put("source", pushQualityOrderRequest.getSource());
        userDefinedValues.put("callId", pushQualityOrderRequest.getCallId());
        pushQualityOrder.setDataType(QualityDataTypeEnum.AUDIO.getCode());
        pushQualityOrder.setIsManual(Boolean.FALSE);
        pushQualityOrder.setQualityDataId(callId);
        UploadRecordingRequest uploadRecordingRequest = new UploadRecordingRequest();
        boolean isSuccess;
        try {
            //组装质检参数和流水表参数
            if (QualityDataTypeEnum.GENESYS.getCode().equals(source) || QualityDataTypeEnum.DU_YAN.getCode().equals(source)) {
                isSuccess = pushQualityOrderService.buildGenesysType(pushQualityOrder, uploadRecordingRequest, userDefinedValues, source);
            } else if (QualityDataTypeEnum.WORK_PHONE.getCode().equals(source)) {
                isSuccess = pushQualityOrderService.buildWorkPhoneType(pushQualityOrder, uploadRecordingRequest, userDefinedValues);
            } else {
                return false;
            }
            if (!isSuccess) {
                log.error("compensation callId is not exist[{}]", callId);
                return false;
            }
            //落流水表
            Integer result = pushQualityOrderService.addPushQualityOrder(pushQualityOrder);
            if (result <= 0) {
                log.error("compensation pushRecordingCheck add pushQualityOrder error [{}]", JSON.toJSONString(pushQualityOrder));
                return false;
            }
            //推送质检
            pushQualityOrderService.recordingCheck(pushQualityOrder, pushQualityOrderRequest.getBizChannel(), uploadRecordingRequest);
        } catch (Exception e) {
            log.error("compensation pushRecordingCheck error,request[{}]", JSON.toJSONString(pushQualityOrderRequest), e);
            return false;
        }
        return true;
    }
}
