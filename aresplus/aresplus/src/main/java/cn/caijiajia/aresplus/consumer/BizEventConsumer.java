package cn.caijiajia.aresplus.consumer;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.utils.JsonUtil;
import cn.caijiajia.aresplus.domain.bo.QualityResultInfoMsg;
import cn.caijiajia.aresplus.dto.common.QAWorkOrderDTO;
import cn.caijiajia.aresplus.dto.common.BizEventCodeConstant;
import cn.caijiajia.aresplus.infrastructure.mapper.*;
import cn.caijiajia.bizevent.bo.EventMessage;
import cn.caijiajia.bizevent.mq.handler.EventBinding;
import cn.caijiajia.bizevent.mq.handler.EventHandler;
import cn.caijiajia.collectioncore.domain.enums.cycle.QualityDataTypeEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 循环AI质检结果事件-消费
 *
 * @author shijianpeng
 */
@Slf4j
@Service
@EventBinding({BizEventCodeConstant.usr_aizj_rst})
public class BizEventConsumer implements EventHandler {
    @Resource
    private PlcCallRecordMapper plcCallRecordMapper;
    @Resource
    private WorkOrderConsumer workOrderConsumer;
    @Resource
    private Configs configs;

    @Override
    public void onEvent(EventMessage eventMessage) {
        // 校验事件Code
        String eventCode = eventMessage.getEventCode();
        if (!BizEventCodeConstant.usr_aizj_rst.equals(eventCode)) {
            log.warn("eventCode is not usr_aizj_rst,eventCode:{}", eventCode);
            return;
        }
        // 转换后的消息
        JSONObject convertedMessage = eventMessage.getConvertedMessage();
        if (convertedMessage == null) {
            log.warn("message is null,eventMessage");
            return;
        }
        String json = convertedMessage.toJSONString();
        log.debug("ai quality result msg:{}", json);
        // 质检结果消息
        QualityResultInfoMsg qualityResultInfoMsg = JsonUtil.readValue(json, QualityResultInfoMsg.class);
        if (qualityResultInfoMsg == null) {
            log.warn("qualityResultInfoMsg is null,msg:{}", json);
            return;
        }
        // 质检元数据类型: 仅需要AUDIO:录音
        String qualityDataType = qualityResultInfoMsg.getQualityDataType();
        if (!QualityDataTypeEnum.AUDIO.getCode().equals(qualityDataType)) {
            log.debug("not create quality,qualityDataType is not AUDIO,qualityDataType:{}", qualityDataType);
            return;
        }
        // 质检元数据ID
        String sourceId = qualityResultInfoMsg.getSourceId();
        // 质检元数据来源
        String qualityDataSource = qualityResultInfoMsg.getQualityDataSource();
        // 坐席id
        String staffId = qualityResultInfoMsg.getStaffId();
        // 会话类型
        String sessionType = this.getSessionTypeCode(qualityResultInfoMsg.getSessionType());
        // 命中的画像标签
        List<QualityResultInfoMsg.EntitiesDTO> entities = qualityResultInfoMsg.getEntities();
        List<String> labelList = CollectionUtils.isEmpty(entities) ? Collections.emptyList() :
                entities.stream()
                        .map(QualityResultInfoMsg.EntitiesDTO::getName)
                        .distinct()
                        .collect(Collectors.toList());
        // 命中的流程质检
        List<QualityResultInfoMsg.ComplexEntitiesDTO> complexEntities = qualityResultInfoMsg.getComplexEntities();
        List<String> processList = CollectionUtils.isEmpty(complexEntities) ? Collections.emptyList() :
                complexEntities.stream()
                        .map(QualityResultInfoMsg.ComplexEntitiesDTO::getName)
                        .distinct()
                        .collect(Collectors.toList());
        // callId
        String qualitySourceKey = qualityResultInfoMsg.getQualitySourceKey();
        String callId = this.getCallId(qualitySourceKey, qualityDataSource);
        // 创建投诉安抚工单
        QAWorkOrderDTO qaWorkOrderDTO = QAWorkOrderDTO.builder()
                .callId(callId)
                .sourceId(sourceId)
                .sessionType(sessionType)
                .staffUserName(staffId)
                .processList(processList)
                .labelList(labelList)
                .build();
        workOrderConsumer.createComplaintWorkOrder(qaWorkOrderDTO);
    }

    /**
     * 获取CallId
     *
     * @param qualitySourceKey  质检源Key
     * @param qualityDataSource 质检源数据
     * @return String
     */
    private String getCallId(String qualitySourceKey, String qualityDataSource) {
        // 工作手机
        if (QualityDataTypeEnum.WORK_PHONE.getCode().equals(qualityDataSource)) {
            // call_uuid = qualitySourceKey
            return plcCallRecordMapper.selectCallIdByCallUuid(qualitySourceKey);
        }
        // GENESYS、DU_YAN、HECC
        return qualitySourceKey;
    }

    /**
     * 翻译会话类型
     *
     * @param sessionValue 会话类型
     * @return String
     */
    private String getSessionTypeCode(String sessionValue) {
        // 默认
        String sessionTypeKey = "UNKNOWN999";
        if (StringUtils.isBlank(sessionValue)) {
            return sessionValue;
        }
        // 翻译
        Map<String, String> workOrderSessionType = configs.getWorkOrderSessionType();
        for (Map.Entry<String, String> session : workOrderSessionType.entrySet()) {
            if (sessionValue.equals(session.getValue())) {
                sessionTypeKey = session.getKey();
                break;
            }
        }
        return sessionTypeKey;
    }

}