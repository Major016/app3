package cn.caijiajia.collectioncore.service.quality;

import cn.caijiajia.collectioncore.common.req.AsrTextReq;
import cn.caijiajia.collectioncore.common.req.SmsRecordByUidsReq;
import cn.caijiajia.collectioncore.common.req.SmsRecordReq;
import cn.caijiajia.collectioncore.common.resp.AsrText;
import cn.caijiajia.collectioncore.common.resp.SmsRecordResp;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.cycle.SmsChatRecordMainMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.PushQualityOrder;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.QualityAsrInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone.WorkPhoneCallRecord;
import cn.caijiajia.collectioncore.repository.WorkPhoneCallRecordBoRepository;
import cn.caijiajia.collectioncore.repository.cycle.PushQualityOrderBORepository;
import cn.caijiajia.collectioncore.repository.cycle.QualityAsrInfoBoRepository;
import cn.caijiajia.collectioncore.service.aicall.AiCallChatLogService;
import cn.caijiajia.collectioncore.util.CycleUtil;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 质检单信息服务类
 * @author: Vinson
 * @version: 1.0
 * @create: 2022-02-09 18:19
 **/
@Slf4j
@Service
public class QualityAsrResultService {

    @Autowired
    private WorkPhoneCallRecordBoRepository workPhoneCallRecordBoRepository;
    @Autowired
    private PushQualityOrderBORepository pushQualityOrderBORepository;
    @Autowired
    private QualityAsrInfoBoRepository qualityAsrInfoBoRepository;
    @Autowired
    private AiCallChatLogService aiCallChatLogService;
    @Autowired
    private SmsChatRecordMainMapper recordMainMapper;


    public List<AsrText> queryAsrResult(AsrTextReq req) {
        List<AsrText> result = Collections.emptyList();
        String callId = req.getCallId();
        String callType = req.getCallType();


        if ("zcAi".equals(callType)) {
            return aiCallChatLogService.getChatLogByCallSerial(callId)
                    .stream()
                    .map(aiCallChatLog -> AsrText.builder()
                            .content(aiCallChatLog.getContent())
                            .role(aiCallChatLog.getRole())
                            .statementId(aiCallChatLog.getConversationId())
                            .statementBegin(aiCallChatLog.getBeginTime())
                            .build()).collect(Collectors.toList());
        }
        String qualityDataId = callId;

        if ("workPhone".equals(callType)) {
            WorkPhoneCallRecord workPhoneCallRecord = workPhoneCallRecordBoRepository.getWorkPhoneCallRecordByCallId(callId);
            if (workPhoneCallRecord == null || StringUtils.isBlank(workPhoneCallRecord.getExternalCallId())) {
                log.warn("workPhone callId:{} 对应的workPhoneCallRecord:{}不存在或externalCallId为空", callId, JSON.toJSONString(workPhoneCallRecord));
                return result;
            }
            qualityDataId = workPhoneCallRecord.getExternalCallId();
        }
        PushQualityOrder pushQualityOrder = pushQualityOrderBORepository.selectByQualityDataId(qualityDataId);
        if (pushQualityOrder == null) {
            log.warn("qualityDataId:{},对应的PushQualityOrder不存在 ", qualityDataId);
            return result;
        }
        String sourceId = String.valueOf(pushQualityOrder.getId());
        Long callbackLogId = qualityAsrInfoBoRepository.latestCallbackId(sourceId);
        if (callbackLogId == null) {
            log.warn("qualityDataId:{},不存在asr数据 ", qualityDataId);
            return result;
        }
        List<QualityAsrInfo> qualityAsrInfos = qualityAsrInfoBoRepository.latestAsrText(callbackLogId, sourceId);

        result = qualityAsrInfos.stream().map(qualityAsrInfo -> AsrText.builder().statementId(qualityAsrInfo.getStatementId()).role(qualityAsrInfo.getSpeakerType().toUpperCase()).content(qualityAsrInfo.getAudioTranslation()).statementBegin(CycleUtil.secondsToTime(qualityAsrInfo.getStatementBegin() != null ? (int) (qualityAsrInfo.getStatementBegin() / 1000) : 0)).build()).collect(Collectors.toList());
        log.info("callId:{},qualityDataId:{},asrTexts:{}", callId, qualityDataId, JSON.toJSONString(result));

        return result;
    }

    public PageBean<SmsRecordResp> smsRecordQuery(SmsRecordReq req) {
        Integer pageNo = req.getPageNum() == null ? 1 : req.getPageNum();
        Integer pageSize = req.getPageSize() == null ? 10 : req.getPageSize();
        PageHelper.startPage(pageNo, pageSize);
        Page<SmsRecordResp> smsRecordRes = (Page<SmsRecordResp>) recordMainMapper.selectByConditions(req);
        if (CollectionUtils.isNotEmpty(smsRecordRes)){
            PageBean<SmsRecordResp> resultPage = new PageBean<>();
            resultPage.setList(smsRecordRes);
            resultPage.setTotal(smsRecordRes.getTotal());
            return resultPage;
        }
        return new PageBean<>();
    }

    /**
     * 根据uids查询短信记录
     * @param req SmsRecordByUidsReq
     * @return PageBean<SmsRecordResp>
     */
    public PageBean<SmsRecordResp> smsRecordQuery(SmsRecordByUidsReq req) {
        Integer pageNo = req.getPageNum() == null ? 1 : req.getPageNum();
        Integer pageSize = req.getPageSize() == null ? 10 : req.getPageSize();
        PageHelper.startPage(pageNo, pageSize);
        Page<SmsRecordResp> smsRecordRes = (Page<SmsRecordResp>) recordMainMapper.selectByConditionsByUids(req);
        if (CollectionUtils.isNotEmpty(smsRecordRes)){
            PageBean<SmsRecordResp> resultPage = new PageBean<>();
            resultPage.setList(smsRecordRes);
            resultPage.setTotal(smsRecordRes.getTotal());
            return resultPage;
        }
        return new PageBean<>();
    }
}
